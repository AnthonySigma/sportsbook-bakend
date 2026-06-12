package com.example.gameplay.controller;

import com.example.gameplay.dto.MovimientoRequest;
import com.example.gameplay.entity.Wallet;
import com.example.gameplay.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // GET http://localhost:8080/api/wallet  -> consultar saldo (RF-06)
    @GetMapping
    public Map<String, Object> consultar(Authentication auth) {
        Wallet wallet = walletService.consultarSaldo(auth.getName());
        return saldoComoMapa(wallet);
    }

    // POST http://localhost:8080/api/wallet/deposito  (RF-07)
    @PostMapping("/deposito")
    public Map<String, Object> depositar(Authentication auth,
                                         @Valid @RequestBody MovimientoRequest req) {
        Wallet wallet = walletService.depositar(auth.getName(), req.getMonto());
        return saldoComoMapa(wallet);
    }

    // POST http://localhost:8080/api/wallet/retiro  (RF-07)
    @PostMapping("/retiro")
    public Map<String, Object> retirar(Authentication auth,
                                       @Valid @RequestBody MovimientoRequest req) {
        Wallet wallet = walletService.retirar(auth.getName(), req.getMonto());
        return saldoComoMapa(wallet);
    }

    // Arma la respuesta con los dos saldos
    private Map<String, Object> saldoComoMapa(Wallet wallet) {
        Map<String, Object> m = new HashMap<>();
        m.put("saldoDisponible", wallet.getSaldoDisponible());
        m.put("saldoRetenido", wallet.getSaldoRetenido());
        return m;
    }

    // Convierte errores de negocio (saldo insuficiente) en respuesta 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}