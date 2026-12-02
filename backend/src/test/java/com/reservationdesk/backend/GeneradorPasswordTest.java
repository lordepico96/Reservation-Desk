package com.reservationdesk.backend;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneradorPasswordTest {

    @Test
    void generarHash() {

        String contrasena = System.getenv("ADMIN_PASSWORD");

        if (contrasena == null || contrasena.isBlank()) {
            throw new IllegalStateException(
                "Falta configurar ADMIN_PASSWORD"
            );
        }

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String hash = encoder.encode(contrasena);

        System.out.println("HASH_BCRYPT=" + hash);
    }
}