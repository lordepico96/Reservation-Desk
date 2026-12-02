
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
@Getter
@Setter
@NoArgsConstructor
public class Notificacion {

    // ==========================================
    // 1. IDENTIFICADOR
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Integer idNotificacion;

    // ==========================================
    // 2. INFORMACIÓN DE LA NOTIFICACIÓN
    // ==========================================

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(
        name = "mensaje",
        nullable = false,
        columnDefinition = "text"
    )
    private String mensaje;

    @Column(name = "medio_envio", nullable = false)
    private String medioEnvio = "WhatsApp";

    @Column(name = "estado_notificacion", nullable = false)
    private String estadoNotificacion = "Pendiente";

    // ==========================================
    // 3. RELACIÓN CON EL RESIDENTE
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_residente", nullable = false)
    private Residente residente;

    // ==========================================
    // 4. RELACIÓN CON PAQUETERÍA
    // ==========================================

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_envio", unique = true)
    private Envio envio;

    // ==========================================
    // 5. RELACIÓN CON CORRESPONDENCIA
    // ==========================================

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_recibo", unique = true)
    private Recibo recibo;
}
