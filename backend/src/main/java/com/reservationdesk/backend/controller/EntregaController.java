
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.EntregaQrDTO;
import com.reservationdesk.backend.dto.EntregaManualDTO;
import com.reservationdesk.backend.dto.EntregaReciboDTO;
import com.reservationdesk.backend.service.EntregaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/entregas")
@RequiredArgsConstructor
public class EntregaController {

    private final EntregaService entregaService;

    // ==========================================
    // 1. ENTREGAR PAQUETE MEDIANTE QR
    // ==========================================

    @PostMapping("/paquetes/qr")
    public ResponseEntity<?> entregarPorQr(
            @Valid @RequestBody EntregaQrDTO dto) {

        try {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(entregaService.entregarPorQr(dto));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 2. ENTREGAR PAQUETE MANUALMENTE
    // ==========================================

    @PostMapping("/paquetes/manual")
    public ResponseEntity<?> entregarManual(
            @Valid @RequestBody EntregaManualDTO dto) {

        try {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(entregaService.entregarManual(dto));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 3. ENTREGAR CORRESPONDENCIA
    // ==========================================

    @PostMapping("/correspondencia")
    public ResponseEntity<?> entregarRecibo(
            @Valid @RequestBody EntregaReciboDTO dto) {

        try {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(entregaService.entregarRecibo(dto));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 4. LISTAR TODAS LAS ENTREGAS
    // ==========================================

    @GetMapping
    public ResponseEntity<?> listarEntregas() {

        return ResponseEntity.ok(
                entregaService.listarEntregas());
    }

    // ==========================================
    // 5. BUSCAR ENTREGA POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                    entregaService.buscarPorId(id));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 6. CONSULTAR ENTREGAS POR APARTAMENTO
    // ==========================================

    @GetMapping("/apartamento/{codigoApto}")
    public ResponseEntity<?> buscarPorApartamento(
            @PathVariable String codigoApto) {

        return ResponseEntity.ok(
                entregaService.buscarPorApartamento(codigoApto));
    }

    // ==========================================
    // 7. MANEJAR CONFLICTOS DE BASE DE DATOS
    // ==========================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> manejarConflicto(
            DataIntegrityViolationException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "mensaje",
                        "No se pudo registrar la entrega. "
                        + "Verifique si ya fue registrada."
                ));
    }
}
