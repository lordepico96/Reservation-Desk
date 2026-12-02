
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Notificacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificacionRepository
        extends JpaRepository<Notificacion, Integer> {

    // ==========================================
    // 1. BUSCAR NOTIFICACIÓN POR PAQUETE
    // ==========================================

    Optional<Notificacion> findByEnvio_IdEnvio(
            Integer idEnvio);

    // ==========================================
    // 2. BUSCAR NOTIFICACIÓN POR RECIBO
    // ==========================================

    Optional<Notificacion> findByRecibo_IdRecibo(
            Integer idRecibo);

    // ==========================================
    // 3. VERIFICAR NOTIFICACIONES EXISTENTES
    // ==========================================

    boolean existsByEnvio_IdEnvio(Integer idEnvio);

    boolean existsByRecibo_IdRecibo(Integer idRecibo);

    // ==========================================
    // 4. CONSULTAR POR ESTADO
    // ==========================================

    List<Notificacion> findByEstadoNotificacion(
            String estadoNotificacion);

    // ==========================================
    // 5. CONSULTAR POR APARTAMENTO
    // ==========================================

    List<Notificacion> findByResidente_CodigoApto(
            String codigoApto);

    // ==========================================
    // 6. CONSULTAR NOTIFICACIONES POR LOTE
    // ==========================================

    List<Notificacion> findByRecibo_Lote_IdLote(
            Integer idLote);

    // ==========================================
    // 7. LISTAR NOTIFICACIONES
    // ==========================================

    List<Notificacion> findAllByOrderByIdNotificacionDesc();

    // ==========================================
    // 8. CONTAR NOTIFICACIONES POR ESTADO
    // ==========================================

    long countByEstadoNotificacion(
            String estadoNotificacion);
}
