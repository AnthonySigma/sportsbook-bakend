package com.example.gameplay.controller;

import com.example.gameplay.dto.ApuestaRequest;
import com.example.gameplay.entity.Apuesta;
import com.example.gameplay.entity.DetalleApuesta;
import com.example.gameplay.service.ApuestaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/apuestas")
public class ApuestaController {

    private final ApuestaService apuestaService;

    public ApuestaController(ApuestaService apuestaService) {
        this.apuestaService = apuestaService;
    }

    // POST http://localhost:8080/api/apuestas
    @PostMapping
    public Map<String, Object> colocar(Authentication auth,
                                       @Valid @RequestBody ApuestaRequest req) {
        Apuesta apuesta = apuestaService.colocar(auth.getName(), req);
        return apuestaComoMapa(apuesta);
    }

    private Map<String, Object> apuestaComoMapa(Apuesta a) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", a.getId());
        m.put("tipo", a.getTipo());
        m.put("estado", a.getEstado());
        m.put("montoArriesgado", a.getMontoArriesgado());
        m.put("momioTotal", a.getMomioTotal());
        m.put("gananciaPotencial", a.getGananciaPotencial());

        List<Map<String, Object>> detalles = new ArrayList<>();
        for (DetalleApuesta d : a.getDetalles()) {
            Map<String, Object> dm = new HashMap<>();
            dm.put("seleccion", d.getSeleccion().getNombre());
            dm.put("momioCapturado", d.getMomioCapturado());
            detalles.add(dm);
        }
        m.put("detalles", detalles);
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}