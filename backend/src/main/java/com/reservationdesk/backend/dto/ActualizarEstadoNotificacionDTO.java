
package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActualizarEstadoNotificacionDTO {

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "Pendiente|Enviada|Fallida",
        message = "El estado de la notificación no es válido"
    )
    private String estadoNotificacion;
}
