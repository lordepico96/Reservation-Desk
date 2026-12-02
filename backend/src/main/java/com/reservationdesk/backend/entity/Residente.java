
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "residente")
@Getter
@Setter
@NoArgsConstructor
public class Residente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_residente")
    private Integer idResidente;

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "telefono_whatsapp", nullable = false, length = 20)
    private String telefonoWhatsapp;

    @Column(name = "correo", length = 100)
    private String correo;

    @Column(name = "interior", nullable = false)
    private Integer interior;

    @Column(name = "apartamento", nullable = false)
    private Integer apartamento;

    @Column(name = "codigo_apto", nullable = false, length = 10)
    private String codigoApto;
}