package com.reservationdesk.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dispositivo_autorizado")
@Getter
@Setter
@NoArgsConstructor
public class DispositivoAutorizado {

    // Identificador del dispositivo
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dispositivo")
    private Integer idDispositivo;

    // Nombre del equipo
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    // computador o celular
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    // Identificador único del registro
    @Column(name = "identificador", nullable = false,
            unique = true, length = 100)
    private String identificador;

    // Hash de la credencial del dispositivo
    @JsonIgnore
    @Column(name = "credencial_hash", length = 255)
    private String credencialHash;

    // pendiente, activo o revocado
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "pendiente";

    // Fecha de registro
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    // Fecha de autorización
    @Column(name = "fecha_autorizacion")
    private LocalDateTime fechaAutorizacion;
}