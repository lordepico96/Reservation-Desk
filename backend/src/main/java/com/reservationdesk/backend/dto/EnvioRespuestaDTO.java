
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
public class EnvioRespuestaDTO {

    // Información del envío
    private Integer idEnvio;
    private String tipoEnvio;
    private String fotoEnvio;
    private String codigoQr;
    private String llaveManual;
    private String estado;
    private LocalDateTime fechaHoraRecibido;

    // Información del residente
    private Integer idResidente;
    private String nombreResidente;
    private String codigoApto;

    // Información del celador que recibe
    private Integer idUsuario;
    private String nombreCelador;
}
