
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.RegistrarReciboIndividualDTO;
import com.reservationdesk.backend.dto.RegistrarReciboMasivoDTO;
import com.reservationdesk.backend.service.ReciboService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/correspondencia")
@RequiredArgsConstructor
public class ReciboController {

    private final ReciboService reciboService;

    // ==========================================
    // 1. REGISTRAR CORRESPONDENCIA INDIVIDUAL
    // ==========================================

    @PostMapping("/individual")
    public ResponseEntity<?> registrarIndividual(
            @Valid @RequestBody RegistrarReciboIndividualDTO dto) {

        try {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(reciboService.registrarIndividual(dto));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 2. REGISTRAR CORRESPONDENCIA MASIVA
    // ==========================================

    @PostMapping("/masiva")
    public ResponseEntity<?> registrarMasiva(
            @Valid @RequestBody RegistrarReciboMasivoDTO dto) {

        try {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(reciboService.registrarMasiva(dto));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 3. LISTAR TODA LA CORRESPONDENCIA
    // ==========================================

    @GetMapping
    public ResponseEntity<?> listarRecibos() {

        return ResponseEntity.ok(
                reciboService.listarRecibos());
    }

    // ==========================================
    // 4. LISTAR CORRESPONDENCIA PENDIENTE
    // ==========================================

    @GetMapping("/pendientes")
    public ResponseEntity<?> listarPendientes() {

        return ResponseEntity.ok(
                reciboService.listarPendientes());
    }

    // ==========================================
    // 5. BUSCAR RECIBO POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        try {
            return ResponseEntity.ok(
                    reciboService.buscarPorId(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 6. BUSCAR POR APARTAMENTO
    // ==========================================

    @GetMapping("/apartamento/{codigoApto}")
    public ResponseEntity<?> buscarPorApartamento(
            @PathVariable String codigoApto) {

        return ResponseEntity.ok(
                reciboService.buscarPorApartamento(codigoApto));
    }

    // ==========================================
    // 7. CONSULTAR RECIBOS DE UN LOTE
    // ==========================================

    @GetMapping("/lotes/{idLote}")
    public ResponseEntity<?> buscarPorLote(
            @PathVariable Integer idLote) {

        try {
            return ResponseEntity.ok(
                    reciboService.buscarPorLote(idLote));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
