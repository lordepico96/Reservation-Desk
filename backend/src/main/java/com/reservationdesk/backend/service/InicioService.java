
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.InicioRespuestaDTO;
import com.reservationdesk.backend.repository.InicioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InicioService {

    private final InicioRepository inicioRepository;

    // ==========================================
    // 1. CONSULTAR ESTADÍSTICAS DE INICIO
    // ==========================================

    @Transactional(readOnly = true)
    public InicioRespuestaDTO consultarEstadisticas() {

        Object[] resultado =
                inicioRepository.consultarEstadisticas();

        // Validar que exista un resultado
        if (resultado == null || resultado.length == 0) {

            throw new IllegalStateException(
                    "No se pudieron consultar las estadísticas");
        }

        // Normalizar el resultado de la consulta nativa
        if (resultado.length == 1
                && resultado[0] instanceof Object[] fila) {

            resultado = fila;
        }

        // Validar las nueve estadísticas esperadas
        if (resultado.length != 9) {

            throw new IllegalStateException(
                    "Resultado de estadísticas no válido");
        }

        InicioRespuestaDTO dto = new InicioRespuestaDTO();

        // ======================================
        // 2. ESTADÍSTICAS GENERALES
        // ======================================

        dto.setTotalRecibidos(convertirLong(resultado[0]));
        dto.setTotalPendientes(convertirLong(resultado[1]));
        dto.setTotalEntregados(convertirLong(resultado[2]));

        // ======================================
        // 3. ESTADÍSTICAS DE PAQUETERÍA
        // ======================================

        dto.setTotalPaquetes(convertirLong(resultado[3]));
        dto.setPaquetesPendientes(convertirLong(resultado[4]));
        dto.setPaquetesEntregados(convertirLong(resultado[5]));

        // ======================================
        // 4. ESTADÍSTICAS DE CORRESPONDENCIA
        // ======================================

        dto.setTotalCorrespondencia(convertirLong(resultado[6]));
        dto.setCorrespondenciaPendiente(convertirLong(resultado[7]));
        dto.setCorrespondenciaEntregada(convertirLong(resultado[8]));

        return dto;
    }

    // ==========================================
    // 5. CONVERTIR RESULTADOS NUMÉRICOS
    // ==========================================

    private long convertirLong(Object valor) {

        return valor == null
                ? 0L
                : ((Number) valor).longValue();
    }
}
