
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "entrega")
@Getter
@Setter
@NoArgsConstructor
public class Entrega {

    // Identificador de la entrega
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrega")
    private Integer idEntrega;

    // Fecha y hora de entrega
    @Column(name = "fecha_hora_entrega", nullable = false)
    private LocalDateTime fechaHoraEntrega;

    // Método de entrega: QR o Manual
    @Column(name = "metodo_entrega", nullable = false)
    private String metodoEntrega;

    // Celador que realiza la entrega
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Paquete entregado (opcional)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_envio", unique = true)
    private Envio envio;

    // Correspondencia entregada (opcional)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_recibo", unique = true)
    private Recibo recibo;

    // Residente que recibe
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_residente", nullable = false)
    private Residente residente;

    // Asignar fecha automáticamente
    @PrePersist
    public void prePersist() {

        if (fechaHoraEntrega == null) {
            fechaHoraEntrega = LocalDateTime.now();
        }
    }
}
