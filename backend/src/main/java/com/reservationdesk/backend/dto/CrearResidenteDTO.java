
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearResidenteDTO {

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    private String apellidos;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20)
    private String telefonoWhatsapp;

    @Email(message = "El correo no es válido")
    @Size(max = 100)
    private String correo;

    @NotNull(message = "El interior es obligatorio")
    @Min(1)
    @Max(8)
    private Integer interior;

    @NotNull(message = "El apartamento es obligatorio")
    @Positive
    private Integer apartamento;
}
