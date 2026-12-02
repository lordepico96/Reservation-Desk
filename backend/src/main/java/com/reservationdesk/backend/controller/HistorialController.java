
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.service.HistorialService;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/historial")
@RequiredArgsConstructor
public class HistorialController {

    private final HistorialService historialService;

    // ==========================================
    // 1. CONSULTAR HISTORIAL GENERAL
    // ==========================================

    @GetMapping
    public ResponseEntity<?> consultarHistorial(

            @RequestParam(required = false)
            String codigoApto,

            @RequestParam(required = false)
            String tipoRegistro,

            @RequestParam(required = false)
            String estado,

            @RequestParam(required = false)
            String periodo,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin) {

        return ResponseEntity.ok(
                historialService.consultarHistorial(
                        codigoApto,
                        tipoRegistro,
                        estado,
                        periodo,
                        fechaInicio,
                        fechaFin
                )
        );
    }

    // ==========================================
    // 2. MANEJAR FILTROS INCORRECTOS
    // ==========================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> manejarError(
            IllegalArgumentException e) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "mensaje", e.getMessage()
                ));
    }
}
