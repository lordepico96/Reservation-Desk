
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.RegistrarPaqueteDTO;
import com.reservationdesk.backend.service.EnvioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/envios")
public class EnvioController {

    private final EnvioService envioService;

    public EnvioController(EnvioService envioService) {

        this.envioService = envioService;
    }

    // ==========================================
    // 1. REGISTRAR PAQUETE
    // ==========================================

    @PostMapping("/paquetes")
    public ResponseEntity<?> registrarPaquete(
            @Valid @RequestBody RegistrarPaqueteDTO datos) {

        try {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(envioService.registrarPaquete(datos));

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 2. LISTAR TODOS LOS PAQUETES
    // ==========================================

    @GetMapping("/paquetes")
    public ResponseEntity<?> listarPaquetes() {

        return ResponseEntity.ok(
                envioService.listarPaquetes());
    }

    // ==========================================
    // 3. LISTAR PAQUETES PENDIENTES
    // ==========================================

    @GetMapping("/paquetes/pendientes")
    public ResponseEntity<?> listarPendientes() {

        return ResponseEntity.ok(
                envioService.listarPendientes());
    }

    // ==========================================
    // 4. BUSCAR PAQUETE POR ID
    // ==========================================

    @GetMapping("/paquetes/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                    envioService.buscarPorId(id));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
