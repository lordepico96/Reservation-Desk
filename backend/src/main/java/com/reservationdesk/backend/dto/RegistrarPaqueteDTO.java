
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarPaqueteDTO {

    // Código del apartamento destinatario
    @NotBlank(message = "El código del apartamento es obligatorio")
    @Pattern(
        regexp = "[1-8][1-6]0[1-4]",
        message = "El código del apartamento no es válido"
    )
    private String codigoApto;

    // Fotografía obligatoria del paquete
    @NotBlank(message = "La fotografía del paquete es obligatoria")
    private String fotoEnvio;
}
