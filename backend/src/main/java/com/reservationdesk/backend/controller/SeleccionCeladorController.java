package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.SeleccionCeladorDTO;
import com.reservationdesk.backend.service.SeleccionCeladorService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/celadores")
public class SeleccionCeladorController {

    private final SeleccionCeladorService seleccionCeladorService;

    public SeleccionCeladorController(
            SeleccionCeladorService seleccionCeladorService) {

        this.seleccionCeladorService = seleccionCeladorService;
    }

    // ==========================================
    // 1. SELECCIONAR O REEMPLAZAR CELADOR
    // ==========================================

    @PostMapping("/seleccionar")
    public ResponseEntity<?> seleccionar(
            @Valid @RequestBody SeleccionCeladorDTO datos) {

        try {

            LocalDateTime vencimiento =
                    seleccionCeladorService.seleccionarCelador(
                            datos.getIdUsuario()
                    );

            return ResponseEntity.ok(
                    Map.of(
                            "mensaje", "Celador seleccionado correctamente",
                            "idUsuario", datos.getIdUsuario(),
                            "venceEn", vencimiento.toString()
                    )
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 2. CONSULTAR TURNO ACTUAL
    // ==========================================

    @GetMapping("/actual")
    public ResponseEntity<?> obtenerActual() {

        try {

            return ResponseEntity.ok(
                    seleccionCeladorService.obtenerTurnoActual()
            );

        } catch (IllegalStateException | IllegalArgumentException e) {

            return ResponseEntity.status(401)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 3. LISTAR CELADORES DISPONIBLES
    // ==========================================

    @GetMapping("/disponibles")
    public ResponseEntity<?> listarCeladoresDisponibles() {

        return ResponseEntity.ok(
                seleccionCeladorService.listarCeladoresDisponibles()
        );
    }
}