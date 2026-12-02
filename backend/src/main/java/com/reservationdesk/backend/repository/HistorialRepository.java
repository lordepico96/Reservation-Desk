
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Envio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistorialRepository
        extends JpaRepository<Envio, Integer> {

    // ==========================================
    // 1. CONSULTAR HISTORIAL UNIFICADO
    // ==========================================

    @Query(value = """
            
            SELECT *
            FROM (

                -- HISTORIAL DE PAQUETERÍA

                SELECT
                    e.id_envio AS id_registro,
                    'Paquete' AS tipo_registro,
                    CAST(NULL AS varchar) AS tipo_correspondencia,
                    'Individual' AS modalidad,

                    r.id_residente,
                    CONCAT(r.nombres, ' ', r.apellidos)
                        AS nombre_residente,
                    r.codigo_apto,

                    e.fecha_hora_recibido AS fecha_recibido,
                    ur.id_usuario AS id_usuario_recibido,
                    ur.nombre AS nombre_celador_recibido,

                    e.estado,

                    en.id_entrega,
                    en.fecha_hora_entrega AS fecha_entrega,
                    ue.id_usuario AS id_usuario_entrega,
                    ue.nombre AS nombre_celador_entrega,
                    en.metodo_entrega,

                    n.estado_notificacion,
                    n.fecha_envio AS fecha_notificacion

                FROM envio e

                INNER JOIN residente r
                    ON e.id_residente = r.id_residente

                INNER JOIN usuario ur
                    ON e.id_usuario = ur.id_usuario

                LEFT JOIN entrega en
                    ON e.id_envio = en.id_envio

                LEFT JOIN usuario ue
                    ON en.id_usuario = ue.id_usuario

                LEFT JOIN notificacion n
                    ON e.id_envio = n.id_envio

                UNION ALL

                -- HISTORIAL DE CORRESPONDENCIA

                SELECT
                    re.id_recibo AS id_registro,
                    'Correspondencia' AS tipo_registro,
                    re.tipo_recibo AS tipo_correspondencia,

                    CASE
                        WHEN re.id_lote IS NULL
                        THEN 'Individual'
                        ELSE 'Masiva'
                    END AS modalidad,

                    r.id_residente,
                    CONCAT(r.nombres, ' ', r.apellidos)
                        AS nombre_residente,
                    r.codigo_apto,

                    re.fecha_recibido,
                    ur.id_usuario AS id_usuario_recibido,
                    ur.nombre AS nombre_celador_recibido,

                    re.estado,

                    en.id_entrega,
                    en.fecha_hora_entrega AS fecha_entrega,
                    ue.id_usuario AS id_usuario_entrega,
                    ue.nombre AS nombre_celador_entrega,
                    en.metodo_entrega,

                    n.estado_notificacion,
                    n.fecha_envio AS fecha_notificacion

                FROM recibo re

                INNER JOIN residente r
                    ON re.id_residente = r.id_residente

                INNER JOIN usuario ur
                    ON re.id_usuario = ur.id_usuario

                LEFT JOIN entrega en
                    ON re.id_recibo = en.id_recibo

                LEFT JOIN usuario ue
                    ON en.id_usuario = ue.id_usuario

                LEFT JOIN notificacion n
                    ON re.id_recibo = n.id_recibo

            ) AS historial

            WHERE
                (CAST(:codigoApto AS varchar) IS NULL
                    OR historial.codigo_apto = :codigoApto)

            AND
                (CAST(:tipoRegistro AS varchar) IS NULL
                    OR historial.tipo_registro = :tipoRegistro)

            AND
                (CAST(:estado AS varchar) IS NULL
                    OR historial.estado = :estado)

            AND
                (CAST(:fechaInicio AS timestamp) IS NULL
                    OR historial.fecha_recibido >= :fechaInicio)

            AND
                (CAST(:fechaFin AS timestamp) IS NULL
                    OR historial.fecha_recibido < :fechaFin)

            ORDER BY
                historial.fecha_recibido DESC,
                historial.tipo_registro,
                historial.id_registro DESC

            """, nativeQuery = true)

    List<Object[]> consultarHistorial(

            @Param("codigoApto")
            String codigoApto,

            @Param("tipoRegistro")
            String tipoRegistro,

            @Param("estado")
            String estado,

            @Param("fechaInicio")
            LocalDateTime fechaInicio,

            @Param("fechaFin")
            LocalDateTime fechaFin
    );
}
