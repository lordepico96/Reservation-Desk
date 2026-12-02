
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.LoteRecibos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoteRecibosRepository
        extends JpaRepository<LoteRecibos, Integer> {

    // Buscar lotes por tipo de correspondencia
    List<LoteRecibos> findByTipoRecibo(String tipoRecibo);

    // Listar lotes desde el más reciente
    List<LoteRecibos> findAllByOrderByFechaLlegadaDesc();

    // Buscar lotes registrados por un celador
    List<LoteRecibos> findByUsuario_IdUsuario(Integer idUsuario);
}
