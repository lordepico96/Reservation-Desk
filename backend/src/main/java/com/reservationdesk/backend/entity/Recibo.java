
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "recibo")
@Getter
@Setter
@NoArgsConstructor
public class Recibo {

    // Identificador del recibo
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recibo")
    private Integer idRecibo;

    // Tipo de correspondencia
    @Column(name = "tipo_recibo", nullable = false)
    private String tipoRecibo;

    // Fecha y hora de recepción
    @Column(name = "fecha_recibido", nullable = false)
    private LocalDateTime fechaRecibido;

    // Estado inicial
    @Column(name = "estado", nullable = false)
    private String estado = "Pendiente";

    // Residente destinatario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_residente", nullable = false)
    private Residente residente;

    // Lote de correspondencia masiva (opcional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lote")
    private LoteRecibos lote;

    // Celador que recibe la correspondencia
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Asignar valores automáticamente
    @PrePersist
    public void prePersist() {

        if (fechaRecibido == null) {
            fechaRecibido = LocalDateTime.now();
        }

        if (estado == null) {
            estado = "Pendiente";
        }
    }
}
