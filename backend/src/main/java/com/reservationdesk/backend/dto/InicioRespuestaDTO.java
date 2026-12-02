
package com.reservationdesk.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InicioRespuestaDTO {

    // ==========================================
    // 1. ESTADÍSTICAS GENERALES
    // ==========================================

    private long totalRecibidos;
    private long totalPendientes;
    private long totalEntregados;

    // ==========================================
    // 2. ESTADÍSTICAS DE PAQUETERÍA
    // ==========================================

    private long totalPaquetes;
    private long paquetesPendientes;
    private long paquetesEntregados;

    // ==========================================
    // 3. ESTADÍSTICAS DE CORRESPONDENCIA
    // ==========================================

    private long totalCorrespondencia;
    private long correspondenciaPendiente;
    private long correspondenciaEntregada;
}
