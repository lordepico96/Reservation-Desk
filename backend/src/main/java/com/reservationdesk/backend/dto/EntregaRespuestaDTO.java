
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
public class EntregaRespuestaDTO {

    // Información de la entrega
    private Integer idEntrega;
    private LocalDateTime fechaHoraEntrega;
    private String metodoEntrega;
    private String tipoEntrega;
    private String estado;

    // Paquete o correspondencia
    private Integer idEnvio;
    private Integer idRecibo;

    // Información del residente
    private Integer idResidente;
    private String nombreResidente;
    private String codigoApto;

    // Celador que recibió originalmente
    private Integer idUsuarioRecibido;
    private String nombreCeladorRecibido;

    // Celador que realizó la entrega
    private Integer idUsuarioEntrega;
    private String nombreCeladorEntrega;
}
