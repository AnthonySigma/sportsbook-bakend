package com.example.gameplay.controller;

import com.example.gameplay.dto.EventoRequest;
import com.example.gameplay.entity.Evento;
import com.example.gameplay.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    // POST http://localhost:8080/api/admin/eventos
    @PostMapping
    public Map<String, Object> crear(@Valid @RequestBody EventoRequest req) {
        Evento evento = eventoService.crear(req);
        return eventoComoMapa(evento);
    }

    // GET http://localhost:8080/api/admin/eventos
    @GetMapping
    public List<Map<String, Object>> listar() {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Evento e : eventoService.listar()) {
            lista.add(eventoComoMapa(e));
        }
        return lista;
    }

    // PUT http://localhost:8080/api/admin/eventos/{id}/suspender
    @PutMapping("/{id}/suspender")
    public Map<String, Object> suspender(@PathVariable Long id) {
        return eventoComoMapa(eventoService.suspender(id));
    }

    // Arma un resumen limpio del evento, sin relaciones que compliquen el JSON
    private Map<String, Object> eventoComoMapa(Evento e) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", e.getId());
        m.put("deporte", e.getDeporte().getNombre());
        m.put("liga", e.getLiga());
        m.put("equipoLocal", e.getEquipoLocal());
        m.put("equipoVisitante", e.getEquipoVisitante());
        m.put("fechaEvento", e.getFechaEvento());
        m.put("estado", e.getEstado());
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}