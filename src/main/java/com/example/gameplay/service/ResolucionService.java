package com.example.gameplay.service;

import com.example.gameplay.dto.ResolverEventoRequest;
import com.example.gameplay.entity.*;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.enums.EstadoSeleccion;
import com.example.gameplay.enums.TipoTransaccion;
import com.example.gameplay.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResolucionService {

    private final EventoRepository eventoRepository;
    private final SeleccionRepository seleccionRepository;
    private final ApuestaRepository apuestaRepository;
    private final WalletRepository walletRepository;
    private final TransaccionRepository transaccionRepository;
    private final AuditoriaApuestaRepository auditoriaApuestaRepository;

    public ResolucionService(EventoRepository eventoRepository,
                             SeleccionRepository seleccionRepository,
                             ApuestaRepository apuestaRepository,
                             WalletRepository walletRepository,
                             TransaccionRepository transaccionRepository,
                             AuditoriaApuestaRepository auditoriaApuestaRepository) {
        this.eventoRepository = eventoRepository;
        this.seleccionRepository = seleccionRepository;
        this.apuestaRepository = apuestaRepository;
        this.walletRepository = walletRepository;
        this.transaccionRepository = transaccionRepository;
        this.auditoriaApuestaRepository = auditoriaApuestaRepository;
    }

    @Transactional
    public Evento resolver(Long eventoId, ResolverEventoRequest req) {

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un evento con id " + eventoId));

        // RN-21: un evento solo se resuelve una vez
        if (evento.getEstado() == EstadoEvento.FINALIZADO) {
            throw new IllegalArgumentException("El evento ya fue resuelto");
        }

        List<Long> ganadoras = req.getSeleccionesGanadoras();

        // 1. Marcar cada seleccion del evento como ganadora o perdedora
        List<Long> seleccionIdsDelEvento = new ArrayList<>();
        for (Mercado mercado : evento.getMercados()) {
            for (Seleccion s : mercado.getSelecciones()) {
                if (ganadoras.contains(s.getId())) {
                    s.setEstado(EstadoSeleccion.GANADORA);
                } else {
                    s.setEstado(EstadoSeleccion.PERDEDORA);
                }
                seleccionRepository.save(s);
                seleccionIdsDelEvento.add(s.getId());
            }
        }

        // 2. Finalizar el evento
        evento.setResultadoFinal(req.getResultadoFinal());
        evento.setEstado(EstadoEvento.FINALIZADO);
        eventoRepository.save(evento);

        // 3. Liquidar las apuestas activas que tocan este evento
        List<Apuesta> apuestas = apuestaRepository.findBySeleccionIds(seleccionIdsDelEvento);
        for (Apuesta apuesta : apuestas) {
            if (apuesta.getEstado() == EstadoApuesta.ACTIVA) {
                liquidar(apuesta);
            }
        }

        return evento;
    }

    private void liquidar(Apuesta apuesta) {

        // Revisar el estado de todas las selecciones de la apuesta
        boolean algunaPendiente = false;
        boolean algunaPerdedora = false;
        for (DetalleApuesta d : apuesta.getDetalles()) {
            EstadoSeleccion estado = d.getSeleccion().getEstado();
            if (estado == EstadoSeleccion.PENDIENTE) {
                algunaPendiente = true;
            }
            if (estado == EstadoSeleccion.PERDEDORA) {
                algunaPerdedora = true;
            }
        }

        // Si falta resolver alguna seleccion (parlay con otro evento pendiente), esperar
        if (algunaPendiente) {
            return;
        }

        Wallet wallet = walletRepository.findByUsuarioId(apuesta.getUsuario().getId())
                .orElseThrow(() -> new IllegalStateException("Billetera no encontrada"));

        BigDecimal monto = apuesta.getMontoArriesgado();
        BigDecimal saldoAntes = wallet.getSaldoDisponible();

        if (algunaPerdedora) {
            // PERDIDA (RN-08, RN-16): se descuenta el retenido; la casa lo conserva
            wallet.setSaldoRetenido(wallet.getSaldoRetenido().subtract(monto));
            walletRepository.save(wallet);
            apuesta.setEstado(EstadoApuesta.PERDIDA);
        } else {
            // GANADA (RN-07): libera el retenido y acredita la ganancia al disponible
            wallet.setSaldoRetenido(wallet.getSaldoRetenido().subtract(monto));
            wallet.setSaldoDisponible(wallet.getSaldoDisponible().add(apuesta.getGananciaPotencial()));
            walletRepository.save(wallet);
            apuesta.setEstado(EstadoApuesta.GANADA);

            // Registrar la transaccion del pago (RN-04)
            Transaccion t = new Transaccion();
            t.setWallet(wallet);
            t.setApuestaId(apuesta.getId());
            t.setTipo(TipoTransaccion.APUESTA_GANADA);
            t.setMonto(apuesta.getGananciaPotencial());
            t.setSaldoResultante(wallet.getSaldoDisponible());
            t.setDescripcion("Apuesta ganada");
            transaccionRepository.save(t);
        }

        apuesta.setFechaResolucion(LocalDateTime.now());
        apuestaRepository.save(apuesta);

        // Auditoria de la liquidacion
        AuditoriaApuesta auditoria = new AuditoriaApuesta();
        auditoria.setApuesta(apuesta);
        auditoria.setUsuario(apuesta.getUsuario());
        auditoria.setMomioOriginal(apuesta.getMomioTotal());
        auditoria.setSaldoAntes(saldoAntes);
        auditoria.setSaldoDespues(wallet.getSaldoDisponible());
        auditoriaApuestaRepository.save(auditoria);
    }
}