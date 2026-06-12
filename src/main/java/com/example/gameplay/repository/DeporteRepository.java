package com.example.gameplay.repository;

import com.example.gameplay.entity.Deporte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeporteRepository extends JpaRepository<Deporte, Integer> {

    boolean existsByNombre(String nombre);
}