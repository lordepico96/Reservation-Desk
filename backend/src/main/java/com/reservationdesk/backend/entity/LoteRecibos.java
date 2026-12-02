
package com.reservationdesk.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "lote_recibos")
@Getter
@Setter
@NoArgsConstructor
public class LoteRecibos {

    // Identificador del lote
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lote")
    private Integer idLote;

    // Tipo de correspondencia
    @Column(name = "tipo_recibo", nullable = false)
    private String tipoRecibo;

    // Fecha y hora de llegada
    @Column(name = "fecha_llegada", nullable = false)
    private LocalDateTime fechaLlegada;

    // Cantidad de recibos registrados
    @Column(name = "cantidad_recibos", nullable = false)
    private Integer cantidadRecibos;

    // Celador que recibe el lote
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Asignar fecha automáticamente
    @PrePersist
    public void prePersist() {

        if (fechaLlegada == null) {
            fechaLlegada = LocalDateTime.now();
        }
    }
}
