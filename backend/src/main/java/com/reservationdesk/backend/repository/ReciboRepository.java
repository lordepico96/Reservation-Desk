
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Recibo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReciboRepository
        extends JpaRepository<Recibo, Integer> {

    // Buscar correspondencia por estado
    List<Recibo> findByEstado(String estado);

    // Buscar correspondencia por tipo
    List<Recibo> findByTipoRecibo(String tipoRecibo);

    // Buscar correspondencia por apartamento
    List<Recibo> findByResidente_CodigoApto(
            String codigoApto);

    // Buscar correspondencia por apartamento y estado
    List<Recibo> findByResidente_CodigoAptoAndEstado(
            String codigoApto, String estado);

    // Buscar recibos pertenecientes a un lote
    List<Recibo> findByLote_IdLote(Integer idLote);

    // Buscar correspondencia individual
    List<Recibo> findByLoteIsNull();

    // Buscar correspondencia masiva
    List<Recibo> findByLoteIsNotNull();

    // Listar correspondencia desde la más reciente
    List<Recibo> findAllByOrderByFechaRecibidoDesc();

    // Contar correspondencia por estado
    long countByEstado(String estado);
}
