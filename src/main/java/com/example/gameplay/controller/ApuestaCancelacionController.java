package com.example.gameplay.controller;

import com.example.gameplay.entity.Apuesta;
import com.example.gameplay.service.ApuestaCancelacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/apuestas")
public class ApuestaCancelacionController {

    private final ApuestaCancelacionService cancelacionService;

    public ApuestaCancelacionController(ApuestaCancelacionService cancelacionService) {
        this.cancelacionService = cancelacionService;
    }

    // PUT http://localhost:8080/api/apuestas/{id}/cancelar
    @PutMapping("/{id}/cancelar")
    public Map<String, Object> cancelar(Authentication auth, @PathVariable Long id) {
        Apuesta apuesta = cancelacionService.cancelar(auth.getName(), id);

        Map<String, Object> m = new HashMap<>();
        m.put("id", apuesta.getId());
        m.put("estado", apuesta.getEstado());
        m.put("montoReembolsado", apuesta.getMontoArriesgado());
        m.put("mensaje", "Apuesta cancelada y monto reembolsado a tu saldo disponible");
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}