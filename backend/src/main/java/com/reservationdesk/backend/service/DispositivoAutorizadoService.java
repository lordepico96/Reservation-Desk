
package com.reservationdesk.backend.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservationdesk.backend.dto.RegistrarDispositivoDTO;
import com.reservationdesk.backend.entity.DispositivoAutorizado;
import com.reservationdesk.backend.repository.DispositivoAutorizadoRepository;

@Service
public class DispositivoAutorizadoService {

    private final DispositivoAutorizadoRepository repositorio;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public DispositivoAutorizadoService(
            DispositivoAutorizadoRepository repositorio,
            PasswordEncoder passwordEncoder) {

        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // 1. REGISTRAR DISPOSITIVO NUEVO
    // ==========================================

    @Transactional
    public DispositivoAutorizado registrarDispositivo(
            RegistrarDispositivoDTO datos) {

        DispositivoAutorizado dispositivo =
                new DispositivoAutorizado();

        dispositivo.setNombre(datos.getNombre().trim());
        dispositivo.setTipo(datos.getTipo().trim());

        // Identificador único generado por el servidor
        dispositivo.setIdentificador(
                UUID.randomUUID().toString()
        );

        // El dispositivo comienza pendiente
        dispositivo.setEstado("pendiente");
        dispositivo.setCredencialHash(null);
        dispositivo.setFechaRegistro(LocalDateTime.now());
        dispositivo.setFechaAutorizacion(null);

        return repositorio.save(dispositivo);
    }

    // ==========================================
    // 2. VERIFICAR CREDENCIAL DEL DISPOSITIVO
    // ==========================================

    @Transactional(readOnly = true)
    public boolean verificarDispositivo(
            String identificador,
            String credencial) {

        if (identificador == null || identificador.isBlank()
                || credencial == null || credencial.isBlank()) {
            return false;
        }

        return repositorio.findByIdentificador(identificador)
                .filter(dispositivo ->
                        "activo".equalsIgnoreCase(
                                dispositivo.getEstado()))
                .filter(dispositivo ->
                        dispositivo.getCredencialHash() != null
                        && !dispositivo.getCredencialHash().isBlank())
                .filter(dispositivo ->
                        passwordEncoder.matches(
                                credencial,
                                dispositivo.getCredencialHash()))
                .isPresent();
    }

    // ==========================================
    // 3. GENERAR CREDENCIAL SEGURA
    // ==========================================

    private String generarCredencial() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // ==========================================
    // 4. AUTORIZAR DISPOSITIVO
    // ==========================================

    @Transactional
    public String autorizarDispositivo(Integer id) {

        DispositivoAutorizado dispositivo = repositorio.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El dispositivo no existe"));

        if (!"pendiente".equalsIgnoreCase(
                dispositivo.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden autorizar dispositivos pendientes");
        }

        String credencial = generarCredencial();

        dispositivo.setCredencialHash(
                passwordEncoder.encode(credencial));

        dispositivo.setEstado("activo");
        dispositivo.setFechaAutorizacion(LocalDateTime.now());

        repositorio.save(dispositivo);

        // La credencial se entrega una sola vez
        return credencial;
    }

    // ==========================================
    // 5. REVOCAR DISPOSITIVO
    // ==========================================

    @Transactional
    public void revocarDispositivo(Integer id) {

        DispositivoAutorizado dispositivo = repositorio.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El dispositivo no existe"));

        dispositivo.setEstado("revocado");
        dispositivo.setCredencialHash(null);

        repositorio.save(dispositivo);
    }
}
