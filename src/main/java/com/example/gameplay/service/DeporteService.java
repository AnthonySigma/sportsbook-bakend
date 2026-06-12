package com.example.gameplay.service;

import com.example.gameplay.entity.Deporte;
import com.example.gameplay.repository.DeporteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeporteService {

    private final DeporteRepository deporteRepository;

    public DeporteService(DeporteRepository deporteRepository) {
        this.deporteRepository = deporteRepository;
    }

    public Deporte crear(String nombre) {
        if (deporteRepository.existsByNombre(nombre)) {
            throw new IllegalArgumentException("Ese deporte ya existe");
        }
        Deporte deporte = new Deporte();
        deporte.setNombre(nombre);
        deporte.setActivo(true);
        return deporteRepository.save(deporte);
    }

    public List<Deporte> listar() {
        return deporteRepository.findAll();
    }
}