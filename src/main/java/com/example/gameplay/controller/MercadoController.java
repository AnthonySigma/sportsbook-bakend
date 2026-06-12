package com.example.gameplay.controller;

import com.example.gameplay.dto.MercadoRequest;
import com.example.gameplay.entity.Mercado;
import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.service.MercadoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/mercados")
public class MercadoController {

    private final MercadoService mercadoService;

    public MercadoController(MercadoService mercadoService) {
        this.mercadoService = mercadoService;
    }

    // POST http://localhost:8080/api/admin/mercados
    @PostMapping
    public Map<String, Object> crear(@Valid @RequestBody MercadoRequest req) {
        Mercado mercado = mercadoService.crear(req);
        return mercadoComoMapa(mercado);
    }

    // Arma un resumen limpio del mercado con sus selecciones
    private Map<String, Object> mercadoComoMapa(Mercado m) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("id", m.getId());
        mapa.put("evento", m.getEvento().getEquipoLocal() + " vs " + m.getEvento().getEquipoVisitante());
        mapa.put("nombre", m.getNombre());
        mapa.put("activo", m.isActivo());

        List<Map<String, Object>> selecciones = new ArrayList<>();
        for (Seleccion s : m.getSelecciones()) {
            Map<String, Object> sm = new HashMap<>();
            sm.put("id", s.getId());
            sm.put("nombre", s.getNombre());
            sm.put("momio", s.getMomio());
            sm.put("estado", s.getEstado());
            selecciones.add(sm);
        }
        mapa.put("selecciones", selecciones);

        return mapa;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}