
package com.reservationdesk.backend.controller;

import com.reservationdesk.backend.dto.InicioRespuestaDTO;
import com.reservationdesk.backend.service.InicioService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inicio")
@RequiredArgsConstructor
public class InicioController {

    private final InicioService inicioService;

    // ==========================================
    // 1. CONSULTAR ESTADÍSTICAS DE INICIO
    // ==========================================

    @GetMapping("/estadisticas")
    public ResponseEntity<InicioRespuestaDTO>
            consultarEstadisticas() {

        return ResponseEntity.ok(
                inicioService.consultarEstadisticas()
        );
    }
}
