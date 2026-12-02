
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntregaReciboDTO {

    // Identificador de la correspondencia
    @NotNull(message = "El recibo es obligatorio")
    @Positive(message = "El identificador no es válido")
    private Integer idRecibo;
}
