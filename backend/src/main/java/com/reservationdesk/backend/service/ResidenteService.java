
package com.reservationdesk.backend.service;

import com.reservationdesk.backend.dto.CrearResidenteDTO;
import com.reservationdesk.backend.dto.ActualizarResidenteDTO;
import com.reservationdesk.backend.entity.Residente;
import com.reservationdesk.backend.repository.ResidenteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResidenteService {

    private final ResidenteRepository residenteRepository;

    public ResidenteService(
            ResidenteRepository residenteRepository) {

        this.residenteRepository = residenteRepository;
    }

    // ==========================================
    // 1. LISTAR TODOS LOS RESIDENTES
    // ==========================================

    @Transactional(readOnly = true)
    public List<Residente> listarResidentes() {

        return residenteRepository.findAll();
    }

    // ==========================================
    // 2. BUSCAR RESIDENTE POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public Residente buscarPorId(Integer id) {

        return residenteRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El residente no existe"));
    }

    // ==========================================
    // 3. BUSCAR POR CÓDIGO DE APARTAMENTO
    // ==========================================

    @Transactional(readOnly = true)
    public Residente buscarPorCodigo(String codigoApto) {

        return residenteRepository
                .findByCodigoApto(codigoApto.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El apartamento no está registrado"));
    }

    // ==========================================
    // 4. GENERAR CÓDIGO DE APARTAMENTO
    // ==========================================

    private String generarCodigoApto(
            Integer interior, Integer apartamento) {

        if (interior == null || interior < 1 || interior > 8) {

            throw new IllegalArgumentException(
                    "El interior debe estar entre 1 y 8");
        }

        if (apartamento == null) {

            throw new IllegalArgumentException(
                    "El apartamento es obligatorio");
        }

        int piso = apartamento / 100;
        int numero = apartamento % 100;

        if (piso < 1 || piso > 6
                || numero < 1 || numero > 4) {

            throw new IllegalArgumentException(
                    "El número de apartamento no es válido");
        }

        return String.valueOf(interior)
                + String.format("%03d", apartamento);
    }

    // ==========================================
    // 5. REGISTRAR RESIDENTE
    // ==========================================

    @Transactional
    public Residente crearResidente(CrearResidenteDTO datos) {

        String codigo = generarCodigoApto(
                datos.getInterior(),
                datos.getApartamento());

        if (residenteRepository.existsByCodigoApto(codigo)) {

            throw new IllegalArgumentException(
                    "El apartamento ya está registrado");
        }

        Residente residente = new Residente();

        asignarDatos(residente, datos, codigo);

        return residenteRepository.save(residente);
    }

    // ==========================================
    // 6. ACTUALIZAR RESIDENTE
    // ==========================================

    @Transactional
    public Residente actualizarResidente(
            Integer id, ActualizarResidenteDTO datos) {

        Residente residente = buscarPorId(id);

        String codigo = generarCodigoApto(
                datos.getInterior(),
                datos.getApartamento());

        if (!codigo.equals(residente.getCodigoApto())
                && residenteRepository.existsByCodigoApto(codigo)) {

            throw new IllegalArgumentException(
                    "El apartamento ya está registrado");
        }

        asignarDatos(residente, datos, codigo);

        return residenteRepository.save(residente);
    }

    // ==========================================
    // 7. ASIGNAR DATOS DEL RESIDENTE
    // ==========================================

    private void asignarDatos(
            Residente residente,
            CrearResidenteDTO datos,
            String codigo) {

        residente.setNombres(datos.getNombres().trim());
        residente.setApellidos(datos.getApellidos().trim());

        residente.setTelefonoWhatsapp(
                datos.getTelefonoWhatsapp().trim());

        residente.setCorreo(
                datos.getCorreo() == null
                        || datos.getCorreo().isBlank()
                        ? null
                        : datos.getCorreo().trim());

        residente.setInterior(datos.getInterior());
        residente.setApartamento(datos.getApartamento());
        residente.setCodigoApto(codigo);
    }
}
