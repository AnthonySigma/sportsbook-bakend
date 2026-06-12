package com.example.gameplay.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    // Estos valores los lee de application.properties
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration; // en milisegundos

    // Construye la clave de firma a partir del texto secreto
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // Genera un token nuevo para un usuario
    public String generarToken(String username) {
        Date ahora = new Date();
        Date vence = new Date(ahora.getTime() + expiration);

        return Jwts.builder()
                .subject(username)        // dato principal: quien es
                .issuedAt(ahora)          // cuando se creo
                .expiration(vence)        // cuando caduca
                .signWith(getKey())       // lo firma con la clave secreta
                .compact();               // lo convierte en el texto final
    }

    // Saca el nombre de usuario guardado dentro del token
    public String extraerUsername(String token) {
        return extraerClaims(token).getSubject();
    }

    // Verifica que el token sea autentico y no haya caducado
    public boolean tokenValido(String token) {
        try {
            Date vence = extraerClaims(token).getExpiration();
            return vence.after(new Date());
        } catch (Exception e) {
            // Si la firma es invalida o esta corrupto, cae aqui
            return false;
        }
    }

    // Lee el contenido (claims) del token, verificando la firma
    private Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}