
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarReciboMasivoDTO {

    // Tipo de correspondencia masiva
    @NotBlank(message = "El tipo de recibo es obligatorio")
    private String tipoRecibo;
}
