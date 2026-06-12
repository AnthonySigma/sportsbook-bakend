package com.example.gameplay.repository;

import com.example.gameplay.entity.Mercado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MercadoRepository extends JpaRepository<Mercado, Long> {

    List<Mercado> findByEventoId(Long eventoId);
}