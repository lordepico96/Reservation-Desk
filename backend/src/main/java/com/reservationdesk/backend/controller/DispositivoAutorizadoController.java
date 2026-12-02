
package com.reservationdesk.backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.reservationdesk.backend.dto.RegistrarDispositivoDTO;
import com.reservationdesk.backend.entity.DispositivoAutorizado;
import com.reservationdesk.backend.service.DispositivoAutorizadoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin/dispositivos")
public class DispositivoAutorizadoController {

    private final DispositivoAutorizadoService dispositivoService;

    public DispositivoAutorizadoController(
            DispositivoAutorizadoService dispositivoService) {
        this.dispositivoService = dispositivoService;
    }

    // ==========================================
    // 1. REGISTRAR DISPOSITIVO
    // ==========================================

    @PostMapping
    public ResponseEntity<?> registrarDispositivo(
            @Valid @RequestBody RegistrarDispositivoDTO datos) {

        DispositivoAutorizado dispositivo =
                dispositivoService.registrarDispositivo(datos);

        return ResponseEntity.status(201).body(
                Map.of(
                        "idDispositivo", dispositivo.getIdDispositivo(),
                        "nombre", dispositivo.getNombre(),
                        "identificador", dispositivo.getIdentificador(),
                        "estado", dispositivo.getEstado()
                )
        );
    }

    // ==========================================
    // 2. AUTORIZAR DISPOSITIVO
    // ==========================================

    @PatchMapping("/{id}/autorizar")
    public ResponseEntity<?> autorizarDispositivo(
            @PathVariable Integer id) {

        try {
            String credencial =
                    dispositivoService.autorizarDispositivo(id);

            // La credencial se entrega una sola vez.
            return ResponseEntity.ok(
                    Map.of("credencial", credencial)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 3. REVOCAR DISPOSITIVO
    // ==========================================

    @PatchMapping("/{id}/revocar")
    public ResponseEntity<?> revocarDispositivo(
            @PathVariable Integer id) {

        try {
            dispositivoService.revocarDispositivo(id);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Dispositivo revocado")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}