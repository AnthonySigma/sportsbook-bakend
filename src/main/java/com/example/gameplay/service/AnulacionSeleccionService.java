package com.example.gameplay.service;

import com.example.gameplay.entity.*;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.enums.EstadoSeleccion;
import com.example.gameplay.enums.TipoApuesta;
import com.example.gameplay.enums.TipoTransaccion;
import com.example.gameplay.repository.ApuestaRepository;
import com.example.gameplay.repository.AuditoriaApuestaRepository;
import com.example.gameplay.repository.SeleccionRepository;
import com.example.gameplay.repository.TransaccionRepository;
import com.example.gameplay.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnulacionSeleccionService {

    private final SeleccionRepository seleccionRepository;
    private final ApuestaRepository apuestaRepository;
    private final WalletRepository walletRepository;
    private final TransaccionRepository transaccionRepository;
    private final AuditoriaApuestaRepository auditoriaApuestaRepository;

    public AnulacionSeleccionService(SeleccionRepository seleccionRepository,
                                     ApuestaRepository apuestaRepository,
                                     WalletRepository walletRepository,
                                     TransaccionRepository transaccionRepository,
                                     AuditoriaApuestaRepository auditoriaApuestaRepository) {
        this.seleccionRepository = seleccionRepository;
        this.apuestaRepository = apuestaRepository;
        this.walletRepository = walletRepository;
        this.transaccionRepository = transaccionRepository;
        this.auditoriaApuestaRepository = auditoriaApuestaRepository;
    }

    @Transactional
    public Seleccion anular(Long seleccionId) {

        Seleccion seleccion = seleccionRepository.findById(seleccionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una seleccion con id " + seleccionId));

        if (seleccion.getEstado() == EstadoSeleccion.ANULADA) {
            throw new IllegalArgumentException("La seleccion ya esta anulada");
        }
        // Solo se anula una seleccion pendiente (su evento no debe estar resuelto)
        if (seleccion.getEstado() != EstadoSeleccion.PENDIENTE) {
            throw new IllegalArgumentException(
                    "Solo se puede anular una seleccion pendiente");
        }

        // 1. Marcar la seleccion como ANULADA
        seleccion.setEstado(EstadoSeleccion.ANULADA);
        seleccionRepository.save(seleccion);

        // 2. Reajustar cada apuesta activa que incluya esta seleccion
        List<Apuesta> apuestas = apuestaRepository.findBySeleccionIds(List.of(seleccionId));
        for (Apuesta apuesta : apuestas) {
            if (apuesta.getEstado() == EstadoApuesta.ACTIVA) {
                recalcular(apuesta);
            }
        }

        return seleccion;
    }

    private void recalcular(Apuesta apuesta) {

        // Selecciones que siguen vigentes (no anuladas)
        List<DetalleApuesta> vigentes = new ArrayList<>();
        for (DetalleApuesta d : apuesta.getDetalles()) {
            if (d.getSeleccion().getEstado() != EstadoSeleccion.ANULADA) {
                vigentes.add(d);
            }
        }

        if (vigentes.isEmpty()) {
            // No queda nada que jugar: se reembolsa toda la apuesta (RN-09)
            reembolsar(apuesta);
        } else {
            // Quedan selecciones: se recalcula el momio total con ellas (RN-17)
            BigDecimal momioTotal = BigDecimal.ONE;
            for (DetalleApuesta d : vigentes) {
                momioTotal = momioTotal.multiply(d.getMomioCapturado());
            }
            momioTotal = momioTotal.setScale(2, RoundingMode.HALF_UP);

            apuesta.setMomioTotal(momioTotal);
            apuesta.setGananciaPotencial(
                    apuesta.getMontoArriesgado().multiply(momioTotal).setScale(2, RoundingMode.HALF_UP));
            // Si quedo una sola seleccion, ahora es simple
            apuesta.setTipo(vigentes.size() == 1 ? TipoApuesta.SIMPLE : TipoApuesta.PARLAY);
            apuestaRepository.save(apuesta);

            // Auditoria (el dinero retenido no cambia, solo el momio)
            Wallet wallet = walletRepository.findByUsuarioId(apuesta.getUsuario().getId())
                    .orElseThrow(() -> new IllegalStateException("Billetera no encontrada"));
            AuditoriaApuesta auditoria = new AuditoriaApuesta();
            auditoria.setApuesta(apuesta);
            auditoria.setUsuario(apuesta.getUsuario());
            auditoria.setMomioOriginal(momioTotal);
            auditoria.setSaldoAntes(wallet.getSaldoDisponible());
            auditoria.setSaldoDespues(wallet.getSaldoDisponible());
            auditoriaApuestaRepository.save(auditoria);
        }
    }

    private void reembolsar(Apuesta apuesta) {
        Wallet wallet = walletRepository.findByUsuarioId(apuesta.getUsuario().getId())
                .orElseThrow(() -> new IllegalStateException("Billetera no encontrada"));

        BigDecimal monto = apuesta.getMontoArriesgado();
        BigDecimal saldoAntes = wallet.getSaldoDisponible();

        // El monto sale de retenido y regresa integro a disponible (RN-09)
        wallet.setSaldoRetenido(wallet.getSaldoRetenido().subtract(monto));
        wallet.setSaldoDisponible(wallet.getSaldoDisponible().add(monto));
        walletRepository.save(wallet);

        apuesta.setEstado(EstadoApuesta.CANCELADA);
        apuesta.setFechaResolucion(LocalDateTime.now());
        apuestaRepository.save(apuesta);

        Transaccion t = new Transaccion();
        t.setWallet(wallet);
        t.setApuestaId(apuesta.getId());
        t.setTipo(TipoTransaccion.APUESTA_REEMBOLSADA);
        t.setMonto(monto);
        t.setSaldoResultante(wallet.getSaldoDisponible());
        t.setDescripcion("Apuesta reembolsada - todas sus selecciones fueron anuladas");
        transaccionRepository.save(t);

        AuditoriaApuesta auditoria = new AuditoriaApuesta();
        auditoria.setApuesta(apuesta);
        auditoria.setUsuario(apuesta.getUsuario());
        auditoria.setMomioOriginal(apuesta.getMomioTotal());
        auditoria.setSaldoAntes(saldoAntes);
        auditoria.setSaldoDespues(wallet.getSaldoDisponible());
        auditoriaApuestaRepository.save(auditoria);
    }
}