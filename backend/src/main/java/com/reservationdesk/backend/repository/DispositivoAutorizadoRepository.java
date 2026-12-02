package com.reservationdesk.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reservationdesk.backend.entity.DispositivoAutorizado;

public interface DispositivoAutorizadoRepository
        extends JpaRepository<DispositivoAutorizado, Integer> {

    // Buscar un dispositivo por su identificador único
    Optional<DispositivoAutorizado> findByIdentificador(
            String identificador
    );

    // Verificar si ya existe un identificador
    boolean existsByIdentificador(
            String identificador
    );
}