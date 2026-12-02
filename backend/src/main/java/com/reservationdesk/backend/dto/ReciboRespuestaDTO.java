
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
public class ReciboRespuestaDTO {

    // Información de la correspondencia
    private Integer idRecibo;
    private String tipoRecibo;
    private String modalidad;
    private String estado;
    private LocalDateTime fechaRecibido;

    // Información del residente
    private Integer idResidente;
    private String nombreResidente;
    private String codigoApto;

    // Información del lote
    private Integer idLote;

    // Información del celador
    private Integer idUsuario;
    private String nombreCelador;
}
