package com.reservationdesk.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SeleccionCeladorDTO {

    @NotNull(message = "Debes seleccionar un celador")
    private Integer idUsuario;
}