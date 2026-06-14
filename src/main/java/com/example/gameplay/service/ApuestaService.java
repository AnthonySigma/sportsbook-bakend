package com.example.gameplay.service;

import com.example.gameplay.dto.ApuestaRequest;
import com.example.gameplay.entity.*;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.enums.TipoApuesta;
import com.example.gameplay.enums.TipoTransaccion;
import com.example.gameplay.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ApuestaService {

    private final UsuarioRepository usuarioRepository;
    private final WalletRepository walletRepository;
    private final SeleccionRepository seleccionRepository;
    private final ApuestaRepository apuestaRepository;
    private final TransaccionRepository transaccionRepository;
    private final AuditoriaApuestaRepository auditoriaApuestaRepository;

    public ApuestaService(UsuarioRepository usuarioRepository,
                          WalletRepository walletRepository,
                          SeleccionRepository seleccionRepository,
                          ApuestaRepository apuestaRepository,
                          TransaccionRepository transaccionRepository,
                          AuditoriaApuestaRepository auditoriaApuestaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.walletRepository = walletRepository;
        this.seleccionRepository = seleccionRepository;
        this.apuestaRepository = apuestaRepository;
        this.transaccionRepository = transaccionRepository;
        this.auditoriaApuestaRepository = auditoriaApuestaRepository;
    }

    @Transactional
    public Apuesta colocar(String username, ApuestaRequest req) {

        // 1. Ubicar al usuario y su billetera
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        Wallet wallet = walletRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new IllegalStateException("El usuario no tiene billetera"));

        // 2. Cargar las selecciones del cupon y validar que todas existan
        List<Seleccion> selecciones = seleccionRepository.findAllById(req.getSeleccionIds());
        if (selecciones.size() != req.getSeleccionIds().size()) {
            throw new IllegalArgumentException("Una o mas selecciones no existen");
        }

        // 3. Validar que cada evento siga abierto - estado PROXIMO (RN-19)
        for (Seleccion s : selecciones) {
            Evento evento = s.getMercado().getEvento();
            if (evento.getEstado() != EstadoEvento.PROXIMO) {
                throw new IllegalArgumentException(
                        "El evento de la seleccion '" + s.getNombre() + "' ya no acepta apuestas");
            }
        }

        // 4. Determinar el tipo: una seleccion = SIMPLE, varias = PARLAY (RN-13)
        TipoApuesta tipo = selecciones.size() == 1 ? TipoApuesta.SIMPLE : TipoApuesta.PARLAY;

        // 5. Calcular el momio total: producto de los momios (RN-14)
        BigDecimal momioTotal = BigDecimal.ONE;
        for (Seleccion s : selecciones) {
            momioTotal = momioTotal.multiply(s.getMomio());
        }
        momioTotal = momioTotal.setScale(2, RoundingMode.HALF_UP);

        // 6. Calcular la ganancia potencial: monto x momio total (RN-15)
        BigDecimal monto = req.getMonto();
        BigDecimal gananciaPotencial = monto.multiply(momioTotal).setScale(2, RoundingMode.HALF_UP);

        // 7. Validar saldo suficiente
        if (wallet.getSaldoDisponible().compareTo(monto) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para colocar la apuesta");
        }

        BigDecimal saldoAntes = wallet.getSaldoDisponible();

        // 8. Mover el dinero: de disponible a retenido (RN-06)
        wallet.setSaldoDisponible(wallet.getSaldoDisponible().subtract(monto));
        wallet.setSaldoRetenido(wallet.getSaldoRetenido().add(monto));
        walletRepository.save(wallet);

        // 9. Crear la apuesta
        Apuesta apuesta = new Apuesta();
        apuesta.setUsuario(usuario);
        apuesta.setMontoArriesgado(monto);
        apuesta.setMomioTotal(momioTotal);
        apuesta.setGananciaPotencial(gananciaPotencial);
        apuesta.setTipo(tipo);
        apuesta.setEstado(EstadoApuesta.ACTIVA);

        // 10. Congelar el momio de cada seleccion en su detalle (RN-11)
        for (Seleccion s : selecciones) {
            DetalleApuesta detalle = new DetalleApuesta();
            detalle.setApuesta(apuesta);
            detalle.setSeleccion(s);
            detalle.setMomioCapturado(s.getMomio()); // se guarda el momio del momento
            apuesta.getDetalles().add(detalle);
        }

        // Al guardar la apuesta, sus detalles se guardan solos (cascade)
        Apuesta guardada = apuestaRepository.save(apuesta);

        // 11. Registrar la transaccion del dinero (RN-04)
        Transaccion t = new Transaccion();
        t.setWallet(wallet);
        t.setApuestaId(guardada.getId());
        t.setTipo(TipoTransaccion.APUESTA_COLOCADA);
        t.setMonto(monto);
        t.setSaldoResultante(wallet.getSaldoDisponible());
        t.setDescripcion("Apuesta colocada");
        transaccionRepository.save(t);

        // 12. Registrar en la auditoria
        AuditoriaApuesta auditoria = new AuditoriaApuesta();
        auditoria.setApuesta(guardada);
        auditoria.setUsuario(usuario);
        auditoria.setMomioOriginal(momioTotal);
        auditoria.setSaldoAntes(saldoAntes);
        auditoria.setSaldoDespues(wallet.getSaldoDisponible());
        auditoriaApuestaRepository.save(auditoria);

        return guardada;
    }
}