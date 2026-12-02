
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntregaQrDTO {

    // Código QR del paquete
    @NotBlank(message = "El código QR es obligatorio")
    private String codigoQr;
}
