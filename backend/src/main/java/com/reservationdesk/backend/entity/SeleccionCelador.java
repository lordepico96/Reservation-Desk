package com.reservationdesk.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "seleccion_celador")
@Getter
@Setter
@NoArgsConstructor
public class SeleccionCelador {

    @Id
    @Column(name = "id_seleccion")
    private Integer idSeleccion;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "fecha_seleccion")
    private LocalDateTime fechaSeleccion;

    @Column(name = "fecha_vencimiento")
    private LocalDateTime fechaVencimiento;
}