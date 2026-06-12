package com.example.gameplay.repository;

import com.example.gameplay.entity.HistorialMomio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialMomioRepository extends JpaRepository<HistorialMomio, Long> {

    List<HistorialMomio> findBySeleccionIdOrderByFechaCambioDesc(Long seleccionId);
}