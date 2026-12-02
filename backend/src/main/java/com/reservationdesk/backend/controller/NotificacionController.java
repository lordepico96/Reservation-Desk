
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.ActualizarEstadoNotificacionDTO;
import com.reservationdesk.backend.service.NotificacionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    // ==========================================
    // 1. LISTAR TODAS LAS NOTIFICACIONES
    // ==========================================

    @GetMapping
    public ResponseEntity<?> listarNotificaciones() {

        return ResponseEntity.ok(
                notificacionService.listarNotificaciones());
    }

    // ==========================================
    // 2. LISTAR NOTIFICACIONES PENDIENTES
    // ==========================================

    @GetMapping("/pendientes")
    public ResponseEntity<?> listarPendientes() {

        return ResponseEntity.ok(
                notificacionService.listarPendientes());
    }

    // ==========================================
    // 3. BUSCAR NOTIFICACIÓN POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                notificacionService.buscarPorId(id));
    }

    // ==========================================
    // 4. BUSCAR NOTIFICACIÓN DE UN PAQUETE
    // ==========================================

    @GetMapping("/paquetes/{idEnvio}")
    public ResponseEntity<?> buscarPorEnvio(
            @PathVariable Integer idEnvio) {

        return ResponseEntity.ok(
                notificacionService.buscarPorEnvio(idEnvio));
    }

    // ==========================================
    // 5. BUSCAR NOTIFICACIÓN DE UN RECIBO
    // ==========================================

    @GetMapping("/recibos/{idRecibo}")
    public ResponseEntity<?> buscarPorRecibo(
            @PathVariable Integer idRecibo) {

        return ResponseEntity.ok(
                notificacionService.buscarPorRecibo(idRecibo));
    }

    // ==========================================
    // 6. CONSULTAR NOTIFICACIONES MASIVAS
    // ==========================================

    @GetMapping("/lotes/{idLote}")
    public ResponseEntity<?> buscarPorLote(
            @PathVariable Integer idLote) {

        return ResponseEntity.ok(
                notificacionService.buscarPorLote(idLote));
    }

    // ==========================================
    // 7. CONSULTAR POR APARTAMENTO
    // ==========================================

    @GetMapping("/apartamento/{codigoApto}")
    public ResponseEntity<?> buscarPorApartamento(
            @PathVariable String codigoApto) {

        return ResponseEntity.ok(
                notificacionService.buscarPorApartamento(
                        codigoApto));
    }

    // ==========================================
    // 8. ACTUALIZAR ESTADO DE NOTIFICACIÓN
    // ==========================================

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody
            ActualizarEstadoNotificacionDTO dto) {

        try {

            return ResponseEntity.ok(
                    notificacionService.actualizarEstado(
                            id, dto));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 9. MANEJAR REGISTROS NO ENCONTRADOS
    // ==========================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> manejarNoEncontrado(
            IllegalArgumentException e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", e.getMessage()));
    }

    // ==========================================
    // 10. MANEJAR CONFLICTOS DE OPERACIÓN
    // ==========================================

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> manejarConflicto(
            IllegalStateException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensaje", e.getMessage()));
    }
}
