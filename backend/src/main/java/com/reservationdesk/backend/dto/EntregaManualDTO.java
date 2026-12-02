
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntregaManualDTO {

    // Llave manual del paquete
    @NotBlank(message = "La llave manual es obligatoria")
    @Pattern(
        regexp = "[0-9]{6}",
        message = "La llave manual debe tener seis dígitos"
    )
    private String llaveManual;
}
