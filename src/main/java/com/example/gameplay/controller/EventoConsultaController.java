package com.example.gameplay.controller;

import com.example.gameplay.service.EventoConsultaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eventos")
public class EventoConsultaController {

    private final EventoConsultaService eventoConsultaService;

    public EventoConsultaController(EventoConsultaService eventoConsultaService) {
        this.eventoConsultaService = eventoConsultaService;
    }

    // GET http://localhost:8080/api/eventos  -> eventos disponibles para apostar
    @GetMapping
    public List<Map<String, Object>> listar() {
        return eventoConsultaService.listarDisponibles();
    }

    // GET http://localhost:8080/api/eventos/{id} -> detalle con mercados y momios
    @GetMapping("/{id}")
    public Map<String, Object> detalle(@PathVariable Long id) {
        return eventoConsultaService.detalle(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}