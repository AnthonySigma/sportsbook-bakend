package com.example.gameplay.controller;

import com.example.gameplay.dto.MomioRequest;
import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.service.SeleccionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/selecciones")
public class SeleccionController {

    private final SeleccionService seleccionService;

    public SeleccionController(SeleccionService seleccionService) {
        this.seleccionService = seleccionService;
    }

    // PUT http://localhost:8080/api/admin/selecciones/{id}/momio
    @PutMapping("/{id}/momio")
    public Map<String, Object> cambiarMomio(@PathVariable Long id,
                                            @Valid @RequestBody MomioRequest req) {
        Seleccion seleccion = seleccionService.cambiarMomio(id, req.getMomio());

        Map<String, Object> m = new HashMap<>();
        m.put("id", seleccion.getId());
        m.put("nombre", seleccion.getNombre());
        m.put("momio", seleccion.getMomio());
        m.put("estado", seleccion.getEstado());
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}