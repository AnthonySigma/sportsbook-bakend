package com.example.gameplay.controller;

import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.service.AnulacionSeleccionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/selecciones")
public class AnulacionSeleccionController {

    private final AnulacionSeleccionService anulacionService;

    public AnulacionSeleccionController(AnulacionSeleccionService anulacionService) {
        this.anulacionService = anulacionService;
    }

    // PUT http://localhost:8080/api/admin/selecciones/{id}/anular
    @PutMapping("/{id}/anular")
    public Map<String, Object> anular(@PathVariable Long id) {
        Seleccion seleccion = anulacionService.anular(id);

        Map<String, Object> m = new HashMap<>();
        m.put("id", seleccion.getId());
        m.put("nombre", seleccion.getNombre());
        m.put("estado", seleccion.getEstado());
        m.put("mensaje", "Seleccion anulada. Las apuestas afectadas fueron reajustadas o reembolsadas.");
        return m;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}