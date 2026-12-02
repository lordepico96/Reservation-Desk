
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarReciboIndividualDTO {

    // Apartamento destinatario
    @NotBlank(message = "El apartamento es obligatorio")
    @Pattern(
        regexp = "[1-8][1-6]0[1-4]",
        message = "El código del apartamento no es válido"
    )
    private String codigoApto;

    // Tipo de correspondencia
    @NotBlank(message = "El tipo de recibo es obligatorio")
    private String tipoRecibo;
}
