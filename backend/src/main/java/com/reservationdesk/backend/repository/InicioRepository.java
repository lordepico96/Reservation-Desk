
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Envio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface InicioRepository
        extends JpaRepository<Envio, Integer> {

    // ==========================================
    // 1. CONSULTAR ESTADÍSTICAS GENERALES
    // ==========================================

    @Query(value = """
            
            SELECT

                p.total + c.total
                    AS total_recibidos,

                p.pendientes + c.pendientes
                    AS total_pendientes,

                p.entregados + c.entregados
                    AS total_entregados,

                p.total AS total_paquetes,
                p.pendientes AS paquetes_pendientes,
                p.entregados AS paquetes_entregados,

                c.total AS total_correspondencia,
                c.pendientes AS correspondencia_pendiente,
                c.entregados AS correspondencia_entregada

            FROM (

                -- ESTADÍSTICAS DE PAQUETERÍA

                SELECT

                    COUNT(*) AS total,

                    COUNT(*) FILTER (
                        WHERE estado = 'Pendiente'
                    ) AS pendientes,

                    COUNT(*) FILTER (
                        WHERE estado = 'Entregado'
                    ) AS entregados

                FROM envio

            ) p

            CROSS JOIN (

                -- ESTADÍSTICAS DE CORRESPONDENCIA

                SELECT

                    COUNT(*) AS total,

                    COUNT(*) FILTER (
                        WHERE estado = 'Pendiente'
                    ) AS pendientes,

                    COUNT(*) FILTER (
                        WHERE estado = 'Entregado'
                    ) AS entregados

                FROM recibo

            ) c

            """, nativeQuery = true)

    Object[] consultarEstadisticas();
}