package com.example.gameplay.controller;

import com.example.gameplay.dto.DeporteRequest;
import com.example.gameplay.entity.Deporte;
import com.example.gameplay.service.DeporteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/deportes")
public class DeporteController {

    private final DeporteService deporteService;

    public DeporteController(DeporteService deporteService) {
        this.deporteService = deporteService;
    }

    // POST http://localhost:8080/api/admin/deportes
    @PostMapping
    public Deporte crear(@Valid @RequestBody DeporteRequest req) {
        return deporteService.crear(req.getNombre());
    }

    // GET http://localhost:8080/api/admin/deportes
    @GetMapping
    public List<Deporte> listar() {
        return deporteService.listar();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}