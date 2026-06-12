package com.example.gameplay.repository;

import com.example.gameplay.entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    // Eventos de un deporte, util para listar despues
    List<Evento> findByDeporteId(Integer deporteId);
}