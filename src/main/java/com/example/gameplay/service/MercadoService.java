package com.example.gameplay.service;

import com.example.gameplay.dto.MercadoRequest;
import com.example.gameplay.dto.SeleccionRequest;
import com.example.gameplay.entity.Evento;
import com.example.gameplay.entity.Mercado;
import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.enums.EstadoEvento;
import com.example.gameplay.enums.EstadoSeleccion;
import com.example.gameplay.repository.EventoRepository;
import com.example.gameplay.repository.MercadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MercadoService {

    private final MercadoRepository mercadoRepository;
    private final EventoRepository eventoRepository;

    public MercadoService(MercadoRepository mercadoRepository,
                          EventoRepository eventoRepository) {
        this.mercadoRepository = mercadoRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional
    public Mercado crear(MercadoRequest req) {
        // 1. Buscar el evento al que pertenece el mercado
        Evento evento = eventoRepository.findById(req.getEventoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un evento con id " + req.getEventoId()));

        // 2. No tiene sentido crear mercados en un evento finalizado
        if (evento.getEstado() == EstadoEvento.FINALIZADO) {
            throw new IllegalArgumentException(
                    "No se pueden crear mercados en un evento finalizado");
        }

        // 3. Crear el mercado
        Mercado mercado = new Mercado();
        mercado.setEvento(evento);
        mercado.setNombre(req.getNombre());
        mercado.setActivo(true);

        // 4. Agregar cada seleccion de la lista al mercado
        for (SeleccionRequest sr : req.getSelecciones()) {
            Seleccion seleccion = new Seleccion();
            seleccion.setMercado(mercado);      // enlazar con el mercado
            seleccion.setNombre(sr.getNombre());
            seleccion.setMomio(sr.getMomio());
            seleccion.setEstado(EstadoSeleccion.PENDIENTE);
            mercado.getSelecciones().add(seleccion);
        }

        // 5. Al guardar el mercado, sus selecciones se guardan solas (cascade)
        return mercadoRepository.save(mercado);
    }
}
    

