package com.example.gameplay.repository;

import com.example.gameplay.entity.Apuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApuestaRepository extends JpaRepository<Apuesta, Long> {

    // Apuestas de un usuario, de la mas reciente a la mas vieja (historial)
    List<Apuesta> findByUsuarioIdOrderByFechaColocacionDesc(Long usuarioId);

    // Apuestas que incluyen alguna de las selecciones indicadas (para liquidar)
    @Query("select distinct a from Apuesta a join a.detalles d where d.seleccion.id in :seleccionIds")
    List<Apuesta> findBySeleccionIds(@Param("seleccionIds") List<Long> seleccionIds);
}