package com.example.gameplay.config;

import com.example.gameplay.service.CustomUserDetailsService;
import com.example.gameplay.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Leer el encabezado "Authorization" de la peticion
        String authHeader = request.getHeader("Authorization");

        // 2. Si no viene un token con formato "Bearer ...", dejar pasar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Quitar el prefijo "Bearer " (7 caracteres) para obtener el token solo
        String token = authHeader.substring(7);

        // 4. Si el token es valido y el usuario aun no esta autenticado en esta peticion
        if (jwtService.tokenValido(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String username = jwtService.extraerUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Crear el objeto de autenticacion con los datos y roles del usuario
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Avisar a Spring que este usuario ya esta autenticado
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        // 5. Continuar con el resto de la cadena
        filterChain.doFilter(request, response);
    }
}