package com.example.gameplay.service;

import com.example.gameplay.entity.Apuesta;
import com.example.gameplay.entity.Usuario;
import com.example.gameplay.enums.EstadoApuesta;
import com.example.gameplay.repository.ApuestaRepository;
import com.example.gameplay.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HistorialApuestaService {

    private final ApuestaRepository apuestaRepository;
    private final UsuarioRepository usuarioRepository;

    public HistorialApuestaService(ApuestaRepository apuestaRepository,
                                   UsuarioRepository usuarioRepository) {
        this.apuestaRepository = apuestaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Apuesta> historial(String username, EstadoApuesta estado) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        List<Apuesta> apuestas =
                apuestaRepository.findByUsuarioIdOrderByFechaColocacionDesc(usuario.getId());

        // Si pidieron un estado especifico, filtramos
        if (estado != null) {
            apuestas = apuestas.stream()
                    .filter(a -> a.getEstado() == estado)
                    .toList();
        }
        return apuestas;
    }
}