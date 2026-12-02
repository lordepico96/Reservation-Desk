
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
public class NotificacionRespuestaDTO {

    // Identificación de la notificación
    private Integer idNotificacion;
    private String tipoNotificacion;

    // Información del mensaje
    private String mensaje;
    private String medioEnvio;
    private String estadoNotificacion;
    private LocalDateTime fechaEnvio;

    // Información del residente
    private Integer idResidente;
    private String nombreResidente;
    private String codigoApto;
    private String telefonoWhatsapp;

    // Referencias al paquete o recibo
    private Integer idEnvio;
    private Integer idRecibo;
    private Integer idLote;

    // Información exclusiva de paquetes
    private String fotoEnvio;
    private String codigoQr;
    private String imagenQr;
    private String llaveManual;

    // Enlace para abrir WhatsApp
    private String enlaceWhatsapp;
}
