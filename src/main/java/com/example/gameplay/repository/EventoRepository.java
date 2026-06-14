package com.example.gameplay.repository;

import com.example.gameplay.entity.Evento;
import com.example.gameplay.enums.EstadoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findByDeporteId(Integer deporteId);

    // Eventos en un estado dado, ordenados por fecha (para el listado publico)
    List<Evento> findByEstadoOrderByFechaEventoAsc(EstadoEvento estado);
}