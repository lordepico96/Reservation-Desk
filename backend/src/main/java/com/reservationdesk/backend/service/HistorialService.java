
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.HistorialRespuestaDTO;
import com.reservationdesk.backend.repository.HistorialRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class HistorialService {

    private final HistorialRepository historialRepository;

    // ==========================================
    // 1. CONSULTAR HISTORIAL GENERAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<HistorialRespuestaDTO> consultarHistorial(
            String codigoApto,
            String tipoRegistro,
            String estado,
            String periodo,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        // Normalizar los filtros recibidos
        codigoApto = normalizarFiltro(codigoApto);
        tipoRegistro = normalizarFiltro(tipoRegistro);
        estado = normalizarFiltro(estado);
        periodo = normalizarFiltro(periodo);

        // Validar apartamento
        if (codigoApto != null
                && !codigoApto.matches("[1-8][1-6]0[1-4]")) {

            throw new IllegalArgumentException(
                    "Código de apartamento no válido");
        }

        // Validar tipo de registro
        if (tipoRegistro != null) {

            if ("Paquete".equalsIgnoreCase(tipoRegistro)) {

                tipoRegistro = "Paquete";

            } else if ("Correspondencia"
                    .equalsIgnoreCase(tipoRegistro)) {

                tipoRegistro = "Correspondencia";

            } else {

                throw new IllegalArgumentException(
                        "Tipo de registro no válido");
            }
        }

        // Validar estado
        if (estado != null) {

            if ("Pendiente".equalsIgnoreCase(estado)) {

                estado = "Pendiente";

            } else if ("Entregado".equalsIgnoreCase(estado)) {

                estado = "Entregado";

            } else {

                throw new IllegalArgumentException(
                        "Estado no válido");
            }
        }

        // ======================================
        // 2. CONFIGURAR FILTROS DE FECHAS
        // ======================================

        LocalDate hoy = LocalDate.now();

        if (periodo == null) {

            periodo = fechaInicio != null || fechaFin != null
                    ? "personalizado"
                    : "todos";
        }

        periodo = periodo.toLowerCase(Locale.ROOT);

        switch (periodo) {

            case "dia":

                fechaInicio = hoy;
                fechaFin = hoy;

                break;

            case "semana":

                fechaInicio = hoy.with(
                        TemporalAdjusters.previousOrSame(
                                DayOfWeek.MONDAY));

                fechaFin = fechaInicio.plusDays(6);

                break;

            case "mes":

                fechaInicio = hoy.withDayOfMonth(1);

                fechaFin = hoy.with(
                        TemporalAdjusters.lastDayOfMonth());

                break;

            case "personalizado":

                if (fechaInicio == null || fechaFin == null) {

                    throw new IllegalArgumentException(
                            "Debe indicar ambas fechas");
                }

                break;

            case "todos":

                fechaInicio = null;
                fechaFin = null;

                break;

            default:

                throw new IllegalArgumentException(
                        "Periodo de consulta no válido");
        }

        // Validar el orden de las fechas
        if (fechaInicio != null
                && fechaFin != null
                && fechaInicio.isAfter(fechaFin)) {

            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser "
                    + "posterior a la fecha final");
        }

        // Convertir fechas a fecha y hora
        LocalDateTime inicio = fechaInicio == null
                ? null
                : fechaInicio.atStartOfDay();

        // Incluir todo el último día del periodo
        LocalDateTime fin = fechaFin == null
                ? null
                : fechaFin.plusDays(1).atStartOfDay();

        // ======================================
        // 3. EJECUTAR CONSULTA EN POSTGRESQL
        // ======================================

        return historialRepository.consultarHistorial(
                        codigoApto,
                        tipoRegistro,
                        estado,
                        inicio,
                        fin
                )
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 4. NORMALIZAR FILTROS
    // ==========================================

    private String normalizarFiltro(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }

    // ==========================================
    // 5. CONVERTIR RESULTADO SQL A DTO
    // ==========================================

    private HistorialRespuestaDTO convertirRespuesta(
            Object[] fila) {

        HistorialRespuestaDTO dto =
                new HistorialRespuestaDTO();

        // Identificación del registro
        dto.setIdRegistro(convertirEntero(fila[0]));
        dto.setTipoRegistro(convertirTexto(fila[1]));
        dto.setTipoCorrespondencia(convertirTexto(fila[2]));
        dto.setModalidad(convertirTexto(fila[3]));

        // Información del residente
        dto.setIdResidente(convertirEntero(fila[4]));
        dto.setNombreResidente(convertirTexto(fila[5]));
        dto.setCodigoApto(convertirTexto(fila[6]));

        // Información de recepción
        dto.setFechaRecibido(convertirFecha(fila[7]));
        dto.setIdUsuarioRecibido(convertirEntero(fila[8]));
        dto.setNombreCeladorRecibido(convertirTexto(fila[9]));

        // Estado del registro
        dto.setEstado(convertirTexto(fila[10]));

        // Información de entrega
        dto.setIdEntrega(convertirEntero(fila[11]));
        dto.setFechaEntrega(convertirFecha(fila[12]));
        dto.setIdUsuarioEntrega(convertirEntero(fila[13]));
        dto.setNombreCeladorEntrega(convertirTexto(fila[14]));
        dto.setMetodoEntrega(convertirTexto(fila[15]));

        // Información de notificación
        dto.setEstadoNotificacion(convertirTexto(fila[16]));
        dto.setFechaNotificacion(convertirFecha(fila[17]));

        return dto;
    }

    // ==========================================
    // 6. CONVERTIR VALORES NUMÉRICOS
    // ==========================================

    private Integer convertirEntero(Object valor) {

        return valor == null
                ? null
                : ((Number) valor).intValue();
    }

    // ==========================================
    // 7. CONVERTIR VALORES DE TEXTO
    // ==========================================

    private String convertirTexto(Object valor) {

        return valor == null
                ? null
                : valor.toString();
    }

    // ==========================================
    // 8. CONVERTIR FECHAS DE POSTGRESQL
    // ==========================================

    private LocalDateTime convertirFecha(Object valor) {

        if (valor == null) {
            return null;
        }

        if (valor instanceof LocalDateTime fecha) {
            return fecha;
        }

        if (valor instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }

        throw new IllegalStateException(
                "Formato de fecha no reconocido");
    }
}
