
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "envio")
@Getter
@Setter
@NoArgsConstructor
public class Envio {

    // Identificador del envío
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_envio")
    private Integer idEnvio;

    // Tipo de envío
    @Column(name = "tipo_envio", nullable = false)
    private String tipoEnvio;

    // Fotografía del paquete
    @Column(name = "foto_envio", nullable = false,
            columnDefinition = "text")
    private String fotoEnvio;

    // Código QR del paquete
    @Column(name = "codigo_qr", nullable = false,
            columnDefinition = "text")
    private String codigoQr;

    // Fecha y hora de recepción
    @Column(name = "fecha_hora_recibido", nullable = false)
    private LocalDateTime fechaHoraRecibido;

    // Estado inicial del envío
    @Column(name = "estado", nullable = false)
    private String estado = "Pendiente";

    // Residente destinatario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_residente", nullable = false)
    private Residente residente;

    // Celador que recibe el envío
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Código para entrega manual
    @Column(name = "llave_manual")
    private String llaveManual;

    // Asignar valores antes de guardar
    @PrePersist
    public void prePersist() {

        if (fechaHoraRecibido == null) {
            fechaHoraRecibido = LocalDateTime.now();
        }

        if (estado == null) {
            estado = "Pendiente";
        }
    }
}
