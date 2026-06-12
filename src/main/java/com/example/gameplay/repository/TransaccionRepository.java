package com.example.gameplay.repository;

import com.example.gameplay.entity.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // Historial de movimientos de una billetera, del mas reciente al mas viejo
    List<Transaccion> findByWalletIdOrderByFechaDesc(Long walletId);
}
