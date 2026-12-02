package com.reservationdesk.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/v1/health")
    public String verificarEstado() {
        return "Reservation Desk funcionando correctamente";
    }
}