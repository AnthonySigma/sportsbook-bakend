package com.example.gameplay.repository;

import com.example.gameplay.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUsuarioId(Long usuarioId);
}