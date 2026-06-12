package com.example.gameplay.service;

import com.example.gameplay.entity.Usuario;
import com.example.gameplay.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Spring llama a este metodo cuando alguien intenta autenticarse
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Busca al usuario en la base; si no existe, lanza error
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + username));

        // 2. Convierte los roles del usuario al formato que entiende Spring
        List<SimpleGrantedAuthority> autoridades = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                .toList();

        // 3. Devuelve un objeto User que Spring usara para autenticar.
        //    Si "activo" es false, Spring no deja iniciar sesion (RN-24).
        return new User(
                usuario.getUsername(),
                usuario.getPassword(),
                usuario.isActivo(),   // enabled (cuenta activa)
                true,                 // cuenta no expirada
                true,                 // credenciales no expiradas
                true,                 // cuenta no bloqueada
                autoridades
        );
    }
}