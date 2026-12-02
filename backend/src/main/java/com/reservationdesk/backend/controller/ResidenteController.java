
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.CrearResidenteDTO;
import com.reservationdesk.backend.dto.ActualizarResidenteDTO;
import com.reservationdesk.backend.service.ResidenteService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/residentes")
public class ResidenteController {

    private final ResidenteService residenteService;

    public ResidenteController(
            ResidenteService residenteService) {

        this.residenteService = residenteService;
    }

    // ==========================================
    // 1. LISTAR TODOS LOS RESIDENTES
    // ==========================================

    @GetMapping
    public ResponseEntity<?> listarResidentes() {

        return ResponseEntity.ok(
                residenteService.listarResidentes());
    }

    // ==========================================
    // 2. BUSCAR RESIDENTE POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                    residenteService.buscarPorId(id));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 3. BUSCAR POR CÓDIGO DE APARTAMENTO
    // ==========================================

    @GetMapping("/codigo/{codigoApto}")
    public ResponseEntity<?> buscarPorCodigo(
            @PathVariable String codigoApto) {

        try {

            return ResponseEntity.ok(
                    residenteService.buscarPorCodigo(codigoApto));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 4. REGISTRAR RESIDENTE
    // ==========================================

    @PostMapping
    public ResponseEntity<?> crearResidente(
            @Valid @RequestBody CrearResidenteDTO datos) {

        try {

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(residenteService.crearResidente(datos));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 5. ACTUALIZAR RESIDENTE
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarResidente(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarResidenteDTO datos) {

        try {

            return ResponseEntity.ok(
                    residenteService.actualizarResidente(id, datos));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
