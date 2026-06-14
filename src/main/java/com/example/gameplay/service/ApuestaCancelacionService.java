package com.example.gameplay.service;

import com.example.gameplay.entity.*;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.enums.TipoTransaccion;
import com.example.gameplay.repository.ApuestaRepository;
import com.example.gameplay.repository.AuditoriaApuestaRepository;
import com.example.gameplay.repository.TransaccionRepository;
import com.example.gameplay.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ApuestaCancelacionService {

    private final ApuestaRepository apuestaRepository;
    private final WalletRepository walletRepository;
    private final TransaccionRepository transaccionRepository;
    private final AuditoriaApuestaRepository auditoriaApuestaRepository;

    public ApuestaCancelacionService(ApuestaRepository apuestaRepository,
                                     WalletRepository walletRepository,
                                     TransaccionRepository transaccionRepository,
                                     AuditoriaApuestaRepository auditoriaApuestaRepository) {
        this.apuestaRepository = apuestaRepository;
        this.walletRepository = walletRepository;
        this.transaccionRepository = transaccionRepository;
        this.auditoriaApuestaRepository = auditoriaApuestaRepository;
    }

    @Transactional
    public Apuesta cancelar(String username, Long apuestaId) {

        Apuesta apuesta = apuestaRepository.findById(apuestaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una apuesta con id " + apuestaId));

        // 1. La apuesta debe ser del usuario que la intenta cancelar
        if (!apuesta.getUsuario().getUsername().equals(username)) {
            throw new IllegalArgumentException("Esta apuesta no te pertenece");
        }

        // 2. Solo se pueden cancelar apuestas activas
        if (apuesta.getEstado() != EstadoApuesta.ACTIVA) {
            throw new IllegalArgumentException("Solo se pueden cancelar apuestas activas");
        }

        // 3. Todos los eventos de la apuesta deben seguir abiertos (PROXIMO)
        for (DetalleApuesta d : apuesta.getDetalles()) {
            Evento evento = d.getSeleccion().getMercado().getEvento();
            if (evento.getEstado() != EstadoEvento.PROXIMO) {
                throw new IllegalArgumentException(
                        "No se puede cancelar: el evento de la seleccion '"
                                + d.getSeleccion().getNombre() + "' ya no esta abierto");
            }
        }

        Wallet wallet = walletRepository.findByUsuarioId(apuesta.getUsuario().getId())
                .orElseThrow(() -> new IllegalStateException("Billetera no encontrada"));

        BigDecimal monto = apuesta.getMontoArriesgado();
        BigDecimal saldoAntes = wallet.getSaldoDisponible();

        // RN-09: el monto sale de retenido y regresa integro a disponible
        wallet.setSaldoRetenido(wallet.getSaldoRetenido().subtract(monto));
        wallet.setSaldoDisponible(wallet.getSaldoDisponible().add(monto));
        walletRepository.save(wallet);

        apuesta.setEstado(EstadoApuesta.CANCELADA);
        apuesta.setFechaResolucion(LocalDateTime.now());
        apuestaRepository.save(apuesta);

        // Registrar la transaccion de reembolso (RN-04)
        Transaccion t = new Transaccion();
        t.setWallet(wallet);
        t.setApuestaId(apuesta.getId());
        t.setTipo(TipoTransaccion.APUESTA_REEMBOLSADA);
        t.setMonto(monto);
        t.setSaldoResultante(wallet.getSaldoDisponible());
        t.setDescripcion("Apuesta cancelada - reembolso");
        transaccionRepository.save(t);

        // Auditoria
        AuditoriaApuesta auditoria = new AuditoriaApuesta();
        auditoria.setApuesta(apuesta);
        auditoria.setUsuario(apuesta.getUsuario());
        auditoria.setMomioOriginal(apuesta.getMomioTotal());
        auditoria.setSaldoAntes(saldoAntes);
        auditoria.setSaldoDespues(wallet.getSaldoDisponible());
        auditoriaApuestaRepository.save(auditoria);

        return apuesta;
    }
}