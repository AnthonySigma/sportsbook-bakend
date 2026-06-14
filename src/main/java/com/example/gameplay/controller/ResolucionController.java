package com.example.gameplay.controller;

import com.example.gameplay.dto.ResolverEventoRequest;
import com.example.gameplay.entity.Evento;
import com.example.gameplay.service.ResolucionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/eventos")
public class ResolucionController {

    private final ResolucionService resolucionService;

    public ResolucionController(ResolucionService resolucionService) {
        this.resolucionService = resolucionService;
    }

    // PUT http://localhost:8080/api/admin/eventos/{id}/resolver
    @PutMapping("/{id}/resolver")
    public Map<String, Object> resolver(@PathVariable Long id,
                                        @Valid @RequestBody ResolverEventoRequest req) {
        Evento evento = resolucionService.resolver(id, req);

        Map<String, Object> m = new HashMap<>();
        m.put("id", evento.getId());
        m.put("estado", evento.getEstado());
        m.put("resultadoFinal", evento.getResultadoFinal());
        m.put("mensaje", "Evento resuelto y apuestas liquidadas");
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}