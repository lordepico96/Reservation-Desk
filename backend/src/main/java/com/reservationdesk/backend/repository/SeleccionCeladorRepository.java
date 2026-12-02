
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.SeleccionCelador;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SeleccionCeladorRepository
        extends JpaRepository<SeleccionCelador, Integer> {

    // Bloquea el registro mientras se cambia el celador
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT s
           FROM SeleccionCelador s
           WHERE s.idSeleccion = 1
           """)
    Optional<SeleccionCelador> obtenerSeleccionParaActualizar();
}
