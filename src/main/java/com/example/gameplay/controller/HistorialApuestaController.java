package com.example.gameplay.controller;

import com.example.gameplay.entity.Apuesta;
import com.example.gameplay.entity.DetalleApuesta;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.service.HistorialApuestaService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/apuestas")
public class HistorialApuestaController {

    private final HistorialApuestaService historialService;

    public HistorialApuestaController(HistorialApuestaService historialService) {
        this.historialService = historialService;
    }

    // GET http://localhost:8080/api/apuestas/historial
    // Opcional: ?estado=ACTIVA  (o GANADA, PERDIDA, CANCELADA)
    @GetMapping("/historial")
    public List<Map<String, Object>> historial(Authentication auth,
                                                @RequestParam(required = false) EstadoApuesta estado) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Apuesta a : historialService.historial(auth.getName(), estado)) {
            lista.add(apuestaComoMapa(a));
        }
        return lista;
    }

    private Map<String, Object> apuestaComoMapa(Apuesta a) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", a.getId());
        m.put("tipo", a.getTipo());
        m.put("estado", a.getEstado());
        m.put("montoArriesgado", a.getMontoArriesgado());
        m.put("momioTotal", a.getMomioTotal());
        m.put("gananciaPotencial", a.getGananciaPotencial());
        m.put("fechaColocacion", a.getFechaColocacion());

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
}