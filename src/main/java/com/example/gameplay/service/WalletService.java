package com.example.gameplay.service;

import com.example.gameplay.entity.Transaccion;
import com.example.gameplay.entity.Usuario;
import com.example.gameplay.entity.Wallet;
import com.example.gameplay.enums.TipoTransaccion;
import com.example.gameplay.repository.TransaccionRepository;
import com.example.gameplay.repository.UsuarioRepository;
import com.example.gameplay.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UsuarioRepository usuarioRepository;
    private final TransaccionRepository transaccionRepository;

    public WalletService(WalletRepository walletRepository,
                         UsuarioRepository usuarioRepository,
                         TransaccionRepository transaccionRepository) {
        this.walletRepository = walletRepository;
        this.usuarioRepository = usuarioRepository;
        this.transaccionRepository = transaccionRepository;
    }

    // Busca la billetera del usuario autenticado (por su username)
    private Wallet obtenerWalletDe(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        return walletRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new IllegalStateException("El usuario no tiene billetera"));
    }

    @Transactional(readOnly = true)
    public Wallet consultarSaldo(String username) {
        return obtenerWalletDe(username);
    }

    @Transactional
    public Wallet depositar(String username, BigDecimal monto) {
        Wallet wallet = obtenerWalletDe(username);
        // Sumar al saldo disponible
        wallet.setSaldoDisponible(wallet.getSaldoDisponible().add(monto));
        walletRepository.save(wallet);
        registrarTransaccion(wallet, TipoTransaccion.DEPOSITO, monto, "Deposito simulado");
        return wallet;
    }

    @Transactional
    public Wallet retirar(String username, BigDecimal monto) {
        Wallet wallet = obtenerWalletDe(username);
        // RN-05: no se puede retirar mas de lo disponible
        if (wallet.getSaldoDisponible().compareTo(monto) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para el retiro");
        }
        wallet.setSaldoDisponible(wallet.getSaldoDisponible().subtract(monto));
        walletRepository.save(wallet);
        registrarTransaccion(wallet, TipoTransaccion.RETIRO, monto, "Retiro simulado");
        return wallet;
    }

    // RN-04: deja constancia del movimiento en el historial
    private void registrarTransaccion(Wallet wallet, TipoTransaccion tipo,
                                      BigDecimal monto, String descripcion) {
        Transaccion t = new Transaccion();
        t.setWallet(wallet);
        t.setTipo(tipo);
        t.setMonto(monto);
        t.setSaldoResultante(wallet.getSaldoDisponible());
        t.setDescripcion(descripcion);
        transaccionRepository.save(t);
    }
}