package com.example.gameplay.service;

import com.example.gameplay.entity.Evento;
import com.example.gameplay.entity.Mercado;
import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventoConsultaService {

    private final EventoRepository eventoRepository;

    public EventoConsultaService(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    // Lista los eventos disponibles para apostar (estado PROXIMO)
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarDisponibles() {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Evento e : eventoRepository.findByEstadoOrderByFechaEventoAsc(EstadoEvento.PROXIMO)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", e.getId());
            m.put("deporte", e.getDeporte().getNombre());
            m.put("liga", e.getLiga());
            m.put("equipoLocal", e.getEquipoLocal());
            m.put("equipoVisitante", e.getEquipoVisitante());
            m.put("fechaEvento", e.getFechaEvento());
            lista.add(m);
        }
        return lista;
    }

    // Detalle de un evento con sus mercados y selecciones (con los momios)
    @Transactional(readOnly = true)
    public Map<String, Object> detalle(Long eventoId) {
        Evento e = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un evento con id " + eventoId));

        Map<String, Object> m = new HashMap<>();
        m.put("id", e.getId());
        m.put("deporte", e.getDeporte().getNombre());
        m.put("liga", e.getLiga());
        m.put("equipoLocal", e.getEquipoLocal());
        m.put("equipoVisitante", e.getEquipoVisitante());
        m.put("fechaEvento", e.getFechaEvento());
        m.put("estado", e.getEstado());

        List<Map<String, Object>> mercados = new ArrayList<>();
        for (Mercado merc : e.getMercados()) {
            if (!merc.isActivo()) {
                continue; // no mostramos mercados suspendidos
            }
            Map<String, Object> mm = new HashMap<>();
            mm.put("id", merc.getId());
            mm.put("nombre", merc.getNombre());

            List<Map<String, Object>> selecciones = new ArrayList<>();
            for (Seleccion s : merc.getSelecciones()) {
                Map<String, Object> sm = new HashMap<>();
                sm.put("id", s.getId());        // este id es el que se usa para apostar
                sm.put("nombre", s.getNombre());
                sm.put("momio", s.getMomio());
                selecciones.add(sm);
            }
            mm.put("selecciones", selecciones);
            mercados.add(mm);
        }
        m.put("mercados", mercados);
        return m;
    }
}