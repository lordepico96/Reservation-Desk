
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Residente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResidenteRepository
        extends JpaRepository<Residente, Integer> {

    // Buscar residente por código de apartamento
    Optional<Residente> findByCodigoApto(String codigoApto);

    // Comprobar si el código ya está registrado
    boolean existsByCodigoApto(String codigoApto);
}
