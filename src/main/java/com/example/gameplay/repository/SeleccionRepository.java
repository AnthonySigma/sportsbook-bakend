package com.example.gameplay.repository;

import com.example.gameplay.entity.Seleccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeleccionRepository extends JpaRepository<Seleccion, Long> {

    List<Seleccion> findByMercadoId(Long mercadoId);
}