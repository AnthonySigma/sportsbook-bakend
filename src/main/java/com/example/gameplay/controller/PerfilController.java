package com.example.gameplay.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class PerfilController {

    // GET http://localhost:8080/api/usuarios/perfil
    // Solo accesible con un token valido.
    @GetMapping("/perfil")
    public Map<String, Object> miPerfil(Authentication authentication) {
        // Spring nos da aqui los datos del usuario autenticado por el filtro
        Map<String, Object> info = new HashMap<>();
        info.put("username", authentication.getName());
        info.put("roles", authentication.getAuthorities());
        info.put("mensaje", "Accediste a una ruta protegida con tu token");
        return info;
    }
}