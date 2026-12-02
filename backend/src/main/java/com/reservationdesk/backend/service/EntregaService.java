
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.EntregaQrDTO;
import com.reservationdesk.backend.dto.EntregaManualDTO;
import com.reservationdesk.backend.dto.EntregaReciboDTO;
import com.reservationdesk.backend.dto.EntregaRespuestaDTO;

import com.reservationdesk.backend.entity.Entrega;
import com.reservationdesk.backend.entity.Envio;
import com.reservationdesk.backend.entity.Recibo;
import com.reservationdesk.backend.entity.Residente;
import com.reservationdesk.backend.entity.Usuario;

import com.reservationdesk.backend.repository.EntregaRepository;
import com.reservationdesk.backend.repository.EnvioRepository;
import com.reservationdesk.backend.repository.ReciboRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final EnvioRepository envioRepository;
    private final ReciboRepository reciboRepository;
    private final SeleccionCeladorService seleccionCeladorService;

    // ==========================================
    // 1. ENTREGAR PAQUETE MEDIANTE QR
    // ==========================================

    @Transactional
    public EntregaRespuestaDTO entregarPorQr(
            EntregaQrDTO dto) {

        Usuario celador =
                seleccionCeladorService.obtenerCeladorActual();

        Envio envio = envioRepository
                .findByCodigoQr(dto.getCodigoQr().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Código QR no encontrado"));

        return registrarEntregaPaquete(
                envio, celador, "QR");
    }

    // ==========================================
    // 2. ENTREGAR PAQUETE MANUALMENTE
    // ==========================================

    @Transactional
    public EntregaRespuestaDTO entregarManual(
            EntregaManualDTO dto) {

        Usuario celador =
                seleccionCeladorService.obtenerCeladorActual();

        Envio envio = envioRepository
                .findByLlaveManual(dto.getLlaveManual())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Llave manual no encontrada"));

        return registrarEntregaPaquete(
                envio, celador, "Manual");
    }

    // ==========================================
    // 3. REGISTRAR ENTREGA DE PAQUETE
    // ==========================================

    private EntregaRespuestaDTO registrarEntregaPaquete(
            Envio envio,
            Usuario celador,
            String metodo) {

        // Verificar que el paquete esté pendiente
        if (!"Pendiente".equals(envio.getEstado())
                || entregaRepository.existsByEnvio_IdEnvio(
                        envio.getIdEnvio())) {

            throw new IllegalStateException(
                    "El paquete no está pendiente de entrega");
        }

        // Crear registro de entrega
        Entrega entrega = new Entrega();

        entrega.setFechaHoraEntrega(LocalDateTime.now());
        entrega.setMetodoEntrega(metodo);
        entrega.setUsuario(celador);
        entrega.setResidente(envio.getResidente());
        entrega.setEnvio(envio);
        entrega.setRecibo(null);

        // Guardar entrega
        Entrega entregaGuardada =
                entregaRepository.save(entrega);

        // Actualizar estado del paquete
        envio.setEstado("Entregado");

        envioRepository.save(envio);

        return convertirRespuesta(entregaGuardada);
    }

    // ==========================================
    // 4. ENTREGAR CORRESPONDENCIA
    // ==========================================

    @Transactional
    public EntregaRespuestaDTO entregarRecibo(
            EntregaReciboDTO dto) {

        Usuario celador =
                seleccionCeladorService.obtenerCeladorActual();

        Recibo recibo = reciboRepository
                .findById(dto.getIdRecibo())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Correspondencia no encontrada"));

        // Verificar que el recibo esté pendiente
        if (!"Pendiente".equals(recibo.getEstado())
                || entregaRepository.existsByRecibo_IdRecibo(
                        recibo.getIdRecibo())) {

            throw new IllegalStateException(
                    "La correspondencia no está pendiente de entrega");
        }

        // Crear registro de entrega
        Entrega entrega = new Entrega();

        entrega.setFechaHoraEntrega(LocalDateTime.now());
        entrega.setMetodoEntrega("Manual");
        entrega.setUsuario(celador);
        entrega.setResidente(recibo.getResidente());
        entrega.setRecibo(recibo);
        entrega.setEnvio(null);

        // Guardar entrega
        Entrega entregaGuardada =
                entregaRepository.save(entrega);

        // Actualizar estado de la correspondencia
        recibo.setEstado("Entregado");

        reciboRepository.save(recibo);

        return convertirRespuesta(entregaGuardada);
    }

    // ==========================================
    // 5. LISTAR TODAS LAS ENTREGAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<EntregaRespuestaDTO> listarEntregas() {

        return entregaRepository
                .findAllByOrderByFechaHoraEntregaDesc()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 6. BUSCAR ENTREGA POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public EntregaRespuestaDTO buscarPorId(Integer id) {

        Entrega entrega = entregaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entrega no encontrada"));

        return convertirRespuesta(entrega);
    }

    // ==========================================
    // 7. CONSULTAR ENTREGAS POR APARTAMENTO
    // ==========================================

    @Transactional(readOnly = true)
    public List<EntregaRespuestaDTO> buscarPorApartamento(
            String codigoApto) {

        return entregaRepository
                .findByResidente_CodigoApto(codigoApto)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 8. CONVERTIR ENTIDAD A DTO
    // ==========================================

    private EntregaRespuestaDTO convertirRespuesta(
            Entrega entrega) {

        Residente residente = entrega.getResidente();

        Usuario celadorEntrega = entrega.getUsuario();

        boolean esPaquete = entrega.getEnvio() != null;

        Usuario celadorRecibido = esPaquete
                ? entrega.getEnvio().getUsuario()
                : entrega.getRecibo().getUsuario();

        return new EntregaRespuestaDTO(

                entrega.getIdEntrega(),
                entrega.getFechaHoraEntrega(),
                entrega.getMetodoEntrega(),

                esPaquete
                        ? "Paquete"
                        : "Correspondencia",

                "Entregado",

                esPaquete
                        ? entrega.getEnvio().getIdEnvio()
                        : null,

                esPaquete
                        ? null
                        : entrega.getRecibo().getIdRecibo(),

                residente.getIdResidente(),

                residente.getNombres() + " "
                        + residente.getApellidos(),

                residente.getCodigoApto(),

                celadorRecibido.getIdUsuario(),
                celadorRecibido.getNombre(),

                celadorEntrega.getIdUsuario(),
                celadorEntrega.getNombre()
        );
    }
}
