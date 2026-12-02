
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Entrega;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EntregaRepository
        extends JpaRepository<Entrega, Integer> {

    // Verificar si un paquete ya fue entregado
    boolean existsByEnvio_IdEnvio(Integer idEnvio);

    // Verificar si un recibo ya fue entregado
    boolean existsByRecibo_IdRecibo(Integer idRecibo);

    // Buscar la entrega de un paquete
    Optional<Entrega> findByEnvio_IdEnvio(Integer idEnvio);

    // Buscar la entrega de un recibo
    Optional<Entrega> findByRecibo_IdRecibo(Integer idRecibo);

    // Consultar entregas por apartamento
    List<Entrega> findByResidente_CodigoApto(
            String codigoApto);

    // Consultar entregas realizadas por un celador
    List<Entrega> findByUsuario_IdUsuario(
            Integer idUsuario);

    // Consultar entregas por método: QR o Manual
    List<Entrega> findByMetodoEntrega(
            String metodoEntrega);

    // Consultar entregas por rango de fechas
    List<Entrega> findByFechaHoraEntregaBetween(
            LocalDateTime inicio,
            LocalDateTime fin);

    // Listar entregas desde la más reciente
    List<Entrega> findAllByOrderByFechaHoraEntregaDesc();
}
