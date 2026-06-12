package com.example.gameplay.controller;

import com.example.gameplay.dto.LoginRequest;
import com.example.gameplay.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                         JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // POST http://localhost:8080/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {

        // 1. El AuthenticationManager verifica usuario y contrasena.
        //    Si no coinciden, lanza una excepcion que atrapamos abajo.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2. Si llegamos aqui, las credenciales son correctas: generamos el token
        String token = jwtService.generarToken(request.getUsername());

        // 3. Devolvemos el token al cliente
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("token", token);
        respuesta.put("tipo", "Bearer");
        respuesta.put("mensaje", "Inicio de sesion exitoso");

        return ResponseEntity.ok(respuesta);
    }

    // Si las credenciales son incorrectas, devuelve 401 con un mensaje claro
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> credencialesInvalidas() {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Usuario o contrasena incorrectos");
        return ResponseEntity.status(401).body(error);
    }
}