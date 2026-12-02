
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.RegistrarReciboIndividualDTO;
import com.reservationdesk.backend.dto.RegistrarReciboMasivoDTO;
import com.reservationdesk.backend.dto.ReciboRespuestaDTO;

import com.reservationdesk.backend.entity.Recibo;
import com.reservationdesk.backend.entity.LoteRecibos;
import com.reservationdesk.backend.entity.Residente;
import com.reservationdesk.backend.entity.Usuario;

import com.reservationdesk.backend.repository.ReciboRepository;
import com.reservationdesk.backend.repository.LoteRecibosRepository;
import com.reservationdesk.backend.repository.ResidenteRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReciboService {

    private final ReciboRepository reciboRepository;
    private final LoteRecibosRepository loteRecibosRepository;
    private final ResidenteRepository residenteRepository;
    private final SeleccionCeladorService seleccionCeladorService;
    private final NotificacionService notificacionService;

    // Tipos permitidos por PostgreSQL
    private static final Set<String> TIPOS_PERMITIDOS = Set.of(
            "agua",
            "luz",
            "gas",
            "bancario",
            "telecomunicaciones"
    );

    // ==========================================
    // 1. REGISTRAR CORRESPONDENCIA INDIVIDUAL
    // ==========================================

    @Transactional
    public ReciboRespuestaDTO registrarIndividual(
            RegistrarReciboIndividualDTO dto) {

        // Obtener el celador activo
        Usuario celador =
                seleccionCeladorService.obtenerCeladorActual();

        // Validar el tipo de correspondencia
        String tipo = validarTipoRecibo(dto.getTipoRecibo());

        // Buscar el apartamento destinatario
        Residente residente = residenteRepository
                .findByCodigoApto(dto.getCodigoApto())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Apartamento no encontrado"));

        // Crear el recibo individual
        Recibo recibo = new Recibo();

        recibo.setTipoRecibo(tipo);
        recibo.setFechaRecibido(LocalDateTime.now());
        recibo.setEstado("Pendiente");
        recibo.setResidente(residente);
        recibo.setUsuario(celador);
        recibo.setLote(null);

        // Guardar el recibo
        Recibo reciboGuardado =
                reciboRepository.save(recibo);

        // Crear automáticamente la notificación
        notificacionService.crearNotificacionRecibo(
                reciboGuardado);

        // Devolver la respuesta
        return convertirRespuesta(reciboGuardado);
    }

    // ==========================================
    // 2. REGISTRAR CORRESPONDENCIA MASIVA
    // ==========================================

    @Transactional
    public List<ReciboRespuestaDTO> registrarMasiva(
            RegistrarReciboMasivoDTO dto) {

        // Obtener el celador activo
        Usuario celador =
                seleccionCeladorService.obtenerCeladorActual();

        // Validar el tipo de correspondencia
        String tipo = validarTipoRecibo(dto.getTipoRecibo());

        // Obtener todos los residentes registrados
        List<Residente> residentes =
                residenteRepository.findAll();

        if (residentes.isEmpty()) {
            throw new IllegalStateException(
                    "No hay residentes registrados");
        }

        LocalDateTime fecha = LocalDateTime.now();

        // Crear el lote masivo
        LoteRecibos lote = new LoteRecibos();

        lote.setTipoRecibo(tipo);
        lote.setFechaLlegada(fecha);
        lote.setCantidadRecibos(residentes.size());
        lote.setUsuario(celador);

        LoteRecibos loteGuardado =
                loteRecibosRepository.save(lote);

        // Lista de recibos individuales del lote
        List<Recibo> recibos = new ArrayList<>();

        // Crear un recibo por cada residente
        for (Residente residente : residentes) {

            Recibo recibo = new Recibo();

            recibo.setTipoRecibo(tipo);
            recibo.setFechaRecibido(fecha);
            recibo.setEstado("Pendiente");
            recibo.setResidente(residente);
            recibo.setUsuario(celador);
            recibo.setLote(loteGuardado);

            recibos.add(recibo);
        }

        // Guardar todos los recibos
        List<Recibo> recibosGuardados =
                reciboRepository.saveAll(recibos);

        // Crear una notificación por cada recibo
        for (Recibo recibo : recibosGuardados) {

            notificacionService.crearNotificacionRecibo(
                    recibo);
        }

        // Devolver todos los recibos registrados
        return recibosGuardados
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 3. LISTAR TODA LA CORRESPONDENCIA
    // ==========================================

    @Transactional(readOnly = true)
    public List<ReciboRespuestaDTO> listarRecibos() {

        return reciboRepository
                .findAllByOrderByFechaRecibidoDesc()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 4. LISTAR CORRESPONDENCIA PENDIENTE
    // ==========================================

    @Transactional(readOnly = true)
    public List<ReciboRespuestaDTO> listarPendientes() {

        return reciboRepository.findByEstado("Pendiente")
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 5. BUSCAR RECIBO POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public ReciboRespuestaDTO buscarPorId(Integer id) {

        Recibo recibo = reciboRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recibo no encontrado"));

        return convertirRespuesta(recibo);
    }

    // ==========================================
    // 6. BUSCAR POR APARTAMENTO
    // ==========================================

    @Transactional(readOnly = true)
    public List<ReciboRespuestaDTO> buscarPorApartamento(
            String codigoApto) {

        return reciboRepository
                .findByResidente_CodigoApto(codigoApto)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 7. CONSULTAR RECIBOS DE UN LOTE
    // ==========================================

    @Transactional(readOnly = true)
    public List<ReciboRespuestaDTO> buscarPorLote(
            Integer idLote) {

        if (!loteRecibosRepository.existsById(idLote)) {
            throw new IllegalArgumentException(
                    "Lote no encontrado");
        }

        return reciboRepository.findByLote_IdLote(idLote)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ==========================================
    // 8. VALIDAR TIPO DE CORRESPONDENCIA
    // ==========================================

    private String validarTipoRecibo(String tipoRecibo) {

        if (tipoRecibo == null || tipoRecibo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de recibo es obligatorio");
        }

        String tipo = tipoRecibo.trim()
                .toLowerCase(Locale.ROOT);

        if (!TIPOS_PERMITIDOS.contains(tipo)) {
            throw new IllegalArgumentException(
                    "Tipo de correspondencia no permitido");
        }

        return tipo;
    }

    // ==========================================
    // 9. CONVERTIR ENTIDAD A DTO
    // ==========================================

    private ReciboRespuestaDTO convertirRespuesta(
            Recibo recibo) {

        Residente residente = recibo.getResidente();
        Usuario usuario = recibo.getUsuario();

        return new ReciboRespuestaDTO(

                recibo.getIdRecibo(),
                recibo.getTipoRecibo(),

                recibo.getLote() == null
                        ? "Individual"
                        : "Masiva",

                recibo.getEstado(),
                recibo.getFechaRecibido(),

                residente.getIdResidente(),
                residente.getNombres() + " "
                        + residente.getApellidos(),

                residente.getCodigoApto(),

                recibo.getLote() == null
                        ? null
                        : recibo.getLote().getIdLote(),

                usuario.getIdUsuario(),
                usuario.getNombre()
        );
    }
}
