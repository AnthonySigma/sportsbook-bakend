package com.example.gameplay.service;

import com.example.gameplay.entity.HistorialMomio;
import com.example.gameplay.entity.Seleccion;
import com.example.gameplay.repository.HistorialMomioRepository;
import com.example.gameplay.repository.SeleccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class SeleccionService {

    private final SeleccionRepository seleccionRepository;
    private final HistorialMomioRepository historialMomioRepository;

    public SeleccionService(SeleccionRepository seleccionRepository,
                            HistorialMomioRepository historialMomioRepository) {
        this.seleccionRepository = seleccionRepository;
        this.historialMomioRepository = historialMomioRepository;
    }

    @Transactional
    public Seleccion cambiarMomio(Long seleccionId, BigDecimal nuevoMomio) {
        // 1. Buscar la seleccion
        Seleccion seleccion = seleccionRepository.findById(seleccionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una seleccion con id " + seleccionId));

        BigDecimal momioAnterior = seleccion.getMomio();

        // 2. Registrar el cambio en el historial ANTES de modificar (RN-12)
        HistorialMomio historial = new HistorialMomio();
        historial.setSeleccion(seleccion);
        historial.setMomioAnterior(momioAnterior);
        historial.setMomioNuevo(nuevoMomio);
        historialMomioRepository.save(historial);

        // 3. Actualizar el momio de la seleccion.
        //    El @Version de Seleccion protege contra cambios simultaneos (RNF-05).
        seleccion.setMomio(nuevoMomio);
        return seleccionRepository.save(seleccion);
    }
}