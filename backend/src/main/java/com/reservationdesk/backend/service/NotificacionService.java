
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.NotificacionRespuestaDTO;
import com.reservationdesk.backend.dto.ActualizarEstadoNotificacionDTO;

import com.reservationdesk.backend.entity.Notificacion;
import com.reservationdesk.backend.entity.Envio;
import com.reservationdesk.backend.entity.Recibo;
import com.reservationdesk.backend.entity.Residente;

import com.reservationdesk.backend.repository.NotificacionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final QrService qrService;
    private final SeleccionCeladorService seleccionCeladorService;

    // ==========================================
    // 1. CREAR NOTIFICACIÓN DE PAQUETE
    // ==========================================

    @Transactional
    public void crearNotificacionPaquete(Envio envio) {

        if (notificacionRepository.existsByEnvio_IdEnvio(
                envio.getIdEnvio())) {
            return;
        }

        Residente residente = envio.getResidente();

        String mensaje =
                "Hola, " + residente.getNombres() + ".\n\n"
                + "Reservation Desk le informa que ha llegado "
                + "un paquete a portería.\n\n"
                + "Apartamento: " + residente.getCodigoApto()
                + "\n"
                + "Llave de entrega: " + envio.getLlaveManual()
                + "\n\n"
                + "Puede reclamar su paquete presentando "
                + "el código QR o la llave de entrega.\n\n"
                + "Gracias.";

        Notificacion notificacion = new Notificacion();

        notificacion.setResidente(residente);
        notificacion.setEnvio(envio);
        notificacion.setRecibo(null);
        notificacion.setMensaje(mensaje);
        notificacion.setMedioEnvio("WhatsApp");
        notificacion.setEstadoNotificacion("Pendiente");
        notificacion.setFechaEnvio(null);

        notificacionRepository.save(notificacion);
    }

    // ==========================================
    // 2. CREAR NOTIFICACIÓN DE CORRESPONDENCIA
    // ==========================================

    @Transactional
    public void crearNotificacionRecibo(Recibo recibo) {

        if (notificacionRepository.existsByRecibo_IdRecibo(
                recibo.getIdRecibo())) {
            return;
        }

        Residente residente = recibo.getResidente();

        String mensaje =
                "Hola, " + residente.getNombres() + ".\n\n"
                + "Reservation Desk le informa que ha llegado "
                + "correspondencia a portería.\n\n"
                + "Apartamento: " + residente.getCodigoApto()
                + "\n"
                + "Tipo de correspondencia: "
                + recibo.getTipoRecibo()
                + "\n\n"
                + "Puede acercarse a portería para reclamarla."
                + "\n\nGracias.";

        Notificacion notificacion = new Notificacion();

        notificacion.setResidente(residente);
        notificacion.setEnvio(null);
        notificacion.setRecibo(recibo);
        notificacion.setMensaje(mensaje);
        notificacion.setMedioEnvio("WhatsApp");
        notificacion.setEstadoNotificacion("Pendiente");
        notificacion.setFechaEnvio(null);

        notificacionRepository.save(notificacion);
    }

    // ==========================================
    // 3. LISTAR NOTIFICACIONES
    // ==========================================

    @Transactional(readOnly = true)
    public List<NotificacionRespuestaDTO> listarNotificaciones() {

        return notificacionRepository
                .findAllByOrderByIdNotificacionDesc()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 4. LISTAR NOTIFICACIONES PENDIENTES
    // ==========================================

    @Transactional(readOnly = true)
    public List<NotificacionRespuestaDTO> listarPendientes() {

        return notificacionRepository
                .findByEstadoNotificacion("Pendiente")
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 5. BUSCAR NOTIFICACIÓN POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public NotificacionRespuestaDTO buscarPorId(Integer id) {

        Notificacion notificacion = notificacionRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notificación no encontrada"));

        return convertirRespuesta(notificacion);
    }

    // ==========================================
    // 6. BUSCAR NOTIFICACIÓN DE UN PAQUETE
    // ==========================================

    @Transactional(readOnly = true)
    public NotificacionRespuestaDTO buscarPorEnvio(
            Integer idEnvio) {

        Notificacion notificacion = notificacionRepository
                .findByEnvio_IdEnvio(idEnvio)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notificación del paquete no encontrada"));

        return convertirRespuesta(notificacion);
    }

    // ==========================================
    // 7. BUSCAR NOTIFICACIÓN DE UN RECIBO
    // ==========================================

    @Transactional(readOnly = true)
    public NotificacionRespuestaDTO buscarPorRecibo(
            Integer idRecibo) {

        Notificacion notificacion = notificacionRepository
                .findByRecibo_IdRecibo(idRecibo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notificación del recibo no encontrada"));

        return convertirRespuesta(notificacion);
    }

    // ==========================================
    // 8. BUSCAR NOTIFICACIONES MASIVAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<NotificacionRespuestaDTO> buscarPorLote(
            Integer idLote) {

        return notificacionRepository
                .findByRecibo_Lote_IdLote(idLote)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 9. BUSCAR POR APARTAMENTO
    // ==========================================

    @Transactional(readOnly = true)
    public List<NotificacionRespuestaDTO> buscarPorApartamento(
            String codigoApto) {

        return notificacionRepository
                .findByResidente_CodigoApto(codigoApto)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 10. ACTUALIZAR ESTADO DE NOTIFICACIÓN
    // ==========================================

    @Transactional
    public NotificacionRespuestaDTO actualizarEstado(
            Integer id,
            ActualizarEstadoNotificacionDTO dto) {

        // Verificar que exista un celador activo
        seleccionCeladorService.obtenerCeladorActual();

        Notificacion notificacion = notificacionRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notificación no encontrada"));

        String estado = dto.getEstadoNotificacion();

        if (!List.of("Pendiente", "Enviada", "Fallida")
                .contains(estado)) {

            throw new IllegalArgumentException(
                    "Estado de notificación no válido");
        }

        // Evitar modificar una notificación ya confirmada
        if ("Enviada".equals(
                notificacion.getEstadoNotificacion())) {

            if ("Enviada".equals(estado)) {
                return convertirRespuesta(notificacion);
            }

            throw new IllegalStateException(
                    "La notificación ya fue confirmada como enviada");
        }

        notificacion.setEstadoNotificacion(estado);

        if ("Enviada".equals(estado)) {

            notificacion.setFechaEnvio(LocalDateTime.now());

        } else {

            notificacion.setFechaEnvio(null);
        }

        return convertirRespuesta(
                notificacionRepository.save(notificacion));
    }

    // ==========================================
    // 11. GENERAR ENLACE DE WHATSAPP
    // ==========================================

    private String generarEnlaceWhatsapp(
            String telefono,
            String mensaje) {

        if (telefono == null || telefono.isBlank()) {
            return null;
        }

        // Eliminar espacios, guiones y otros caracteres
        String numero = telefono.replaceAll("[^0-9]", "");

        // Agregar indicativo de Colombia si es un celular local
        if (numero.matches("3[0-9]{9}")) {
            numero = "57" + numero;
        }

        // Validar formato internacional básico
        if (!numero.matches("[1-9][0-9]{7,14}")) {
            return null;
        }

        // Codificar el mensaje para utilizarlo en una URL
        String mensajeCodificado = URLEncoder.encode(
                mensaje,
                StandardCharsets.UTF_8
        ).replace("+", "%20");

        return "https://wa.me/"
                + numero
                + "?text="
                + mensajeCodificado;
    }

    // ==========================================
    // 12. CONVERTIR ENTIDAD A DTO
    // ==========================================

    private NotificacionRespuestaDTO convertirRespuesta(
            Notificacion notificacion) {

        Residente residente = notificacion.getResidente();

        Envio envio = notificacion.getEnvio();

        Recibo recibo = notificacion.getRecibo();

        NotificacionRespuestaDTO dto =
                new NotificacionRespuestaDTO();

        dto.setIdNotificacion(
                notificacion.getIdNotificacion());

        dto.setMensaje(notificacion.getMensaje());

        dto.setMedioEnvio(notificacion.getMedioEnvio());

        dto.setEstadoNotificacion(
                notificacion.getEstadoNotificacion());

        dto.setFechaEnvio(notificacion.getFechaEnvio());

        // Información del residente
        dto.setIdResidente(residente.getIdResidente());

        dto.setNombreResidente(
                residente.getNombres() + " "
                + residente.getApellidos());

        dto.setCodigoApto(residente.getCodigoApto());

        dto.setTelefonoWhatsapp(
                residente.getTelefonoWhatsapp());

        // Información exclusiva de paquetes
        if (envio != null) {

            dto.setTipoNotificacion("Paquete");

            dto.setIdEnvio(envio.getIdEnvio());

            dto.setFotoEnvio(envio.getFotoEnvio());

            dto.setCodigoQr(envio.getCodigoQr());

            dto.setLlaveManual(envio.getLlaveManual());

            dto.setImagenQr(
                    qrService.generarQrBase64(
                            envio.getCodigoQr()));
        }

        // Información exclusiva de correspondencia
        if (recibo != null) {

            dto.setTipoNotificacion(
                    recibo.getLote() == null
                    ? "Correspondencia Individual"
                    : "Correspondencia Masiva");

            dto.setIdRecibo(recibo.getIdRecibo());

            if (recibo.getLote() != null) {

                dto.setIdLote(
                        recibo.getLote().getIdLote());
            }
        }

        // Generar enlace para abrir WhatsApp
        dto.setEnlaceWhatsapp(
                generarEnlaceWhatsapp(
                        residente.getTelefonoWhatsapp(),
                        notificacion.getMensaje()
                )
        );

        return dto;
    }
}
