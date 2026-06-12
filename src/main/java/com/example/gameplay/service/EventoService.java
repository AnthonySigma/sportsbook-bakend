package com.example.gameplay.service;

import com.example.gameplay.dto.EventoRequest;
import com.example.gameplay.entity.Deporte;
import com.example.gameplay.entity.Evento;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.repository.DeporteRepository;
import com.example.gameplay.repository.EventoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final DeporteRepository deporteRepository;

    public EventoService(EventoRepository eventoRepository,
                         DeporteRepository deporteRepository) {
        this.eventoRepository = eventoRepository;
        this.deporteRepository = deporteRepository;
    }

    public Evento crear(EventoRequest req) {
        // 1. Buscar el deporte por su id; si no existe, error
        Deporte deporte = deporteRepository.findById(req.getDeporteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un deporte con id " + req.getDeporteId()));

        // 2. Crear el evento y enlazarlo al deporte
        Evento evento = new Evento();
        evento.setDeporte(deporte);
        evento.setLiga(req.getLiga());
        evento.setEquipoLocal(req.getEquipoLocal());
        evento.setEquipoVisitante(req.getEquipoVisitante());
        evento.setFechaEvento(req.getFechaEvento());
        evento.setEstado(EstadoEvento.PROXIMO); // nace como proximo

        return eventoRepository.save(evento);
    }

    public List<Evento> listar() {
        return eventoRepository.findAll();
    }

    // Suspender un evento (deja de aceptar apuestas, RN-20)
    public Evento suspender(Long eventoId) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un evento con id " + eventoId));
        evento.setEstado(EstadoEvento.SUSPENDIDO);
        return eventoRepository.save(evento);
    }
}