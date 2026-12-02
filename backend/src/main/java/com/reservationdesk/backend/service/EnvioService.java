
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.RegistrarPaqueteDTO;
import com.reservationdesk.backend.dto.EnvioRespuestaDTO;

import com.reservationdesk.backend.entity.Envio;
import com.reservationdesk.backend.entity.Residente;
import com.reservationdesk.backend.entity.Usuario;

import com.reservationdesk.backend.repository.EnvioRepository;
import com.reservationdesk.backend.repository.ResidenteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

@Service
public class EnvioService {

    private final EnvioRepository envioRepository;
    private final ResidenteRepository residenteRepository;
    private final SeleccionCeladorService seleccionCeladorService;
    private final NotificacionService notificacionService;

    private final SecureRandom random = new SecureRandom();

    public EnvioService(
            EnvioRepository envioRepository,
            ResidenteRepository residenteRepository,
            SeleccionCeladorService seleccionCeladorService,
            NotificacionService notificacionService) {

        this.envioRepository = envioRepository;
        this.residenteRepository = residenteRepository;
        this.seleccionCeladorService = seleccionCeladorService;
        this.notificacionService = notificacionService;
    }

    // ==========================================
    // 1. REGISTRAR PAQUETE
    // ==========================================

    @Transactional
    public EnvioRespuestaDTO registrarPaquete(
            RegistrarPaqueteDTO datos) {

        // Obtener el celador con turno activo
        Usuario celador = seleccionCeladorService
                .obtenerCeladorActual();

        // Buscar al residente destinatario
        Residente residente = residenteRepository
                .findByCodigoApto(datos.getCodigoApto())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El apartamento no está registrado"));

        // Validar fotografía
        if (datos.getFotoEnvio() == null
                || datos.getFotoEnvio().isBlank()) {

            throw new IllegalArgumentException(
                    "La fotografía es obligatoria");
        }

        // Crear el paquete
        Envio envio = new Envio();

        envio.setTipoEnvio("Paquete");
        envio.setFotoEnvio(datos.getFotoEnvio());
        envio.setCodigoQr(generarCodigoQr());
        envio.setLlaveManual(generarLlaveManual());
        envio.setFechaHoraRecibido(LocalDateTime.now());
        envio.setEstado("Pendiente");
        envio.setResidente(residente);
        envio.setUsuario(celador);

        // Guardar en PostgreSQL
        Envio envioGuardado = envioRepository.save(envio);

        // Generar automáticamente la notificación pendiente
        notificacionService.crearNotificacionPaquete(
                envioGuardado);

        return convertirRespuesta(envioGuardado);
    }

    // ==========================================
    // 2. GENERAR CÓDIGO QR
    // ==========================================

    private String generarCodigoQr() {

        String codigo;

        do {

            codigo = "RD-" + UUID.randomUUID().toString();

        } while (envioRepository.existsByCodigoQr(codigo));

        return codigo;
    }

    // ==========================================
    // 3. GENERAR LLAVE MANUAL
    // ==========================================

    private String generarLlaveManual() {

        String llave;

        do {

            llave = String.valueOf(
                    100000 + random.nextInt(900000));

        } while (envioRepository.existsByLlaveManual(llave));

        return llave;
    }

    // ==========================================
    // 4. LISTAR TODOS LOS PAQUETES
    // ==========================================

    @Transactional(readOnly = true)
    public List<EnvioRespuestaDTO> listarPaquetes() {

        return envioRepository.findByTipoEnvio("Paquete")
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 5. LISTAR PAQUETES PENDIENTES
    // ==========================================

    @Transactional(readOnly = true)
    public List<EnvioRespuestaDTO> listarPendientes() {

        return envioRepository
                .findByTipoEnvioAndEstado(
                        "Paquete", "Pendiente")
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 6. BUSCAR PAQUETE POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public EnvioRespuestaDTO buscarPorId(Integer id) {

        Envio envio = envioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El paquete no existe"));

        return convertirRespuesta(envio);
    }

    // ==========================================
    // 7. CONVERTIR ENTIDAD A DTO
    // ==========================================

    private EnvioRespuestaDTO convertirRespuesta(Envio envio) {

        EnvioRespuestaDTO respuesta = new EnvioRespuestaDTO();

        respuesta.setIdEnvio(envio.getIdEnvio());
        respuesta.setTipoEnvio(envio.getTipoEnvio());
        respuesta.setFotoEnvio(envio.getFotoEnvio());
        respuesta.setCodigoQr(envio.getCodigoQr());
        respuesta.setLlaveManual(envio.getLlaveManual());
        respuesta.setEstado(envio.getEstado());

        respuesta.setFechaHoraRecibido(
                envio.getFechaHoraRecibido());

        // Datos del residente
        respuesta.setIdResidente(
                envio.getResidente().getIdResidente());

        respuesta.setNombreResidente(
                envio.getResidente().getNombres()
                + " "
                + envio.getResidente().getApellidos());

        respuesta.setCodigoApto(
                envio.getResidente().getCodigoApto());

        // Datos del celador
        respuesta.setIdUsuario(
                envio.getUsuario().getIdUsuario());

        respuesta.setNombreCelador(
                envio.getUsuario().getNombre());

        return respuesta;
    }
}
