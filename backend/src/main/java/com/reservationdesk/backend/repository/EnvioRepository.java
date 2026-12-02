
package com.reservationdesk.backend.repository;

import com.reservationdesk.backend.entity.Envio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnvioRepository
        extends JpaRepository<Envio, Integer> {

    // Buscar envío por código QR
    Optional<Envio> findByCodigoQr(String codigoQr);

    // Buscar envío por llave manual
    Optional<Envio> findByLlaveManual(String llaveManual);

    // Comprobar si el código QR ya existe
    boolean existsByCodigoQr(String codigoQr);

    // Comprobar si la llave manual ya existe
    boolean existsByLlaveManual(String llaveManual);

    // Buscar envíos por estado
    List<Envio> findByEstado(String estado);

    // Buscar envíos por tipo
    List<Envio> findByTipoEnvio(String tipoEnvio);

    // Buscar envíos por tipo y estado
    List<Envio> findByTipoEnvioAndEstado(
            String tipoEnvio, String estado);

    // Buscar envíos por código de apartamento
    List<Envio> findByResidente_CodigoApto(String codigoApto);

    // Contar envíos por estado
    long countByEstado(String estado);
}
