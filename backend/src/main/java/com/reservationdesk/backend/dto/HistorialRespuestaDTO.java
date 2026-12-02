
package com.reservationdesk.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialRespuestaDTO {

    // Identificación del registro
    private Integer idRegistro;
    private String tipoRegistro;
    private String tipoCorrespondencia;
    private String modalidad;

    // Información del residente
    private Integer idResidente;
    private String nombreResidente;
    private String codigoApto;

    // Información de recepción
    private LocalDateTime fechaRecibido;
    private Integer idUsuarioRecibido;
    private String nombreCeladorRecibido;

    // Estado del registro
    private String estado;

    // Información de entrega
    private Integer idEntrega;
    private LocalDateTime fechaEntrega;
    private Integer idUsuarioEntrega;
    private String nombreCeladorEntrega;
    private String metodoEntrega;

    // Información de notificación
    private String estadoNotificacion;
    private LocalDateTime fechaNotificacion;
}
