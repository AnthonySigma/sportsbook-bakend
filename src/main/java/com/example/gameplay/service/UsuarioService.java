package com.example.gameplay.service;

import com.example.gameplay.dto.RegistroRequest;
import com.example.gameplay.entity.Rol;
import com.example.gameplay.entity.Usuario;
import com.example.gameplay.entity.Wallet;
import com.example.gameplay.repository.RolRepository;
import com.example.gameplay.repository.UsuarioRepository;
import com.example.gameplay.repository.WalletRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring inyecta solo estas dependencias por el constructor
    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          WalletRepository walletRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // @Transactional: si algo falla a la mitad, se deshace todo (no queda
    // un usuario sin billetera). Es la consistencia que pide tu RNF-05.
    @Transactional
    public Usuario registrar(RegistroRequest req) {

        // 1. Validar que el usuario y el correo no esten repetidos
        if (usuarioRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya esta en uso");
        }
        if (usuarioRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }

        // 2. Validar mayoria de edad (RF-02 / RN-22)
        int edad = Period.between(req.getFechaNacimiento(), LocalDate.now()).getYears();
        if (edad < 18) {
            throw new IllegalArgumentException("Debes ser mayor de edad (18 anos) para registrarte");
        }

        // 3. Crear el usuario, cifrando la contrasena con BCrypt (RNF-01)
        Usuario usuario = new Usuario();
        usuario.setUsername(req.getUsername());
        usuario.setEmail(req.getEmail());
        usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        usuario.setNombre(req.getNombre());
        usuario.setApellido(req.getApellido());
        usuario.setFechaNacimiento(req.getFechaNacimiento());
        usuario.setActivo(true);

        // 4. Asignar el rol por defecto (apostador)
        Rol rolUser = rolRepository.findByNombre("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException(
                        "El rol ROLE_USER no existe. Insertalo primero en la tabla roles."));
        usuario.getRoles().add(rolUser);

        Usuario guardado = usuarioRepository.save(usuario);

        // 5. Crear su billetera con saldo en cero (RN-01)
        Wallet wallet = new Wallet();
        wallet.setUsuario(guardado);
        wallet.setSaldoDisponible(BigDecimal.ZERO);
        wallet.setSaldoRetenido(BigDecimal.ZERO);
        walletRepository.save(wallet);

        return guardado;
    }
}