
package com.reservationdesk.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservationdesk.backend.entity.SeleccionCelador;
import com.reservationdesk.backend.entity.Usuario;
import com.reservationdesk.backend.repository.SeleccionCeladorRepository;
import com.reservationdesk.backend.repository.UsuarioRepository;

@Service
public class SeleccionCeladorService {

    private static final Integer ID_SELECCION_GLOBAL = 1;

    private final UsuarioRepository usuarioRepository;
    private final SeleccionCeladorRepository seleccionRepository;

    public SeleccionCeladorService(
            UsuarioRepository usuarioRepository,
            SeleccionCeladorRepository seleccionRepository) {

        this.usuarioRepository = usuarioRepository;
        this.seleccionRepository = seleccionRepository;
    }

    // ==========================================
    // 1. VALIDAR CELADOR ACTIVO
    // ==========================================

    public Usuario validarCelador(Integer idUsuario) {

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario seleccionado no existe"
                ));

        if (!"celador".equalsIgnoreCase(usuario.getTipoUsuario())) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado no es un celador"
            );
        }

        if (!"activo".equalsIgnoreCase(usuario.getEstadoUsuario())) {
            throw new IllegalArgumentException(
                    "El celador no se encuentra activo"
            );
        }

        return usuario;
    }

    // ==========================================
    // 2. SELECCIONAR O REEMPLAZAR CELADOR
    // ==========================================

    @Transactional
    public LocalDateTime seleccionarCelador(Integer idUsuario) {

        Usuario celador = validarCelador(idUsuario);

        SeleccionCelador seleccion = seleccionRepository
                .obtenerSeleccionParaActualizar()
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el registro de selección global"
                ));

        LocalDateTime ahora = LocalDateTime.now();

        // Permitir el cambio de celador en cualquier momento.
        // Cada selección inicia un nuevo turno de dos horas.

        LocalDateTime vencimiento = ahora.plusHours(2);

        seleccion.setIdUsuario(celador.getIdUsuario());
        seleccion.setFechaSeleccion(ahora);
        seleccion.setFechaVencimiento(vencimiento);

        seleccionRepository.save(seleccion);

        return vencimiento;
    }

    // ==========================================
    // 3. CONSULTAR CELADOR ACTUAL
    // ==========================================

    @Transactional(readOnly = true)
    public Usuario obtenerCeladorActual() {

        SeleccionCelador seleccion = seleccionRepository
                .findById(ID_SELECCION_GLOBAL)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el registro de selección global"
                ));

        if (seleccion.getIdUsuario() == null
                || seleccion.getFechaVencimiento() == null) {

            throw new IllegalStateException(
                    "No hay un celador seleccionado"
            );
        }

        // Comprobar si las dos horas ya terminaron
        if (!LocalDateTime.now().isBefore(
                seleccion.getFechaVencimiento())) {

            throw new IllegalStateException(
                    "La selección del celador ha vencido"
            );
        }

        return validarCelador(seleccion.getIdUsuario());
    }

    // Consultar los datos completos del turno vigente.
@Transactional(readOnly = true)
public Map<String, Object> obtenerTurnoActual() {

    SeleccionCelador seleccion = seleccionRepository
            .findById(ID_SELECCION_GLOBAL)
            .orElseThrow(() -> new IllegalStateException(
                    "No existe el registro de selección global"
            ));

    if (seleccion.getIdUsuario() == null
            || seleccion.getFechaVencimiento() == null) {

        throw new IllegalStateException(
                "No hay un celador seleccionado"
        );
    }

    if (!LocalDateTime.now().isBefore(
            seleccion.getFechaVencimiento())) {

        throw new IllegalStateException(
                "La selección del celador ha vencido"
        );
    }

    Usuario celador = validarCelador(
            seleccion.getIdUsuario()
    );

    return Map.of(
            "idUsuario", celador.getIdUsuario(),
            "nombre", celador.getNombre(),
            "venceEn", seleccion.getFechaVencimiento().toString()
    );
}

    // ==========================================
    // 4. LISTAR CELADORES ACTIVOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listarCeladoresDisponibles() {

        return usuarioRepository.findAll()
                .stream()
                .filter(usuario ->
                        "celador".equalsIgnoreCase(usuario.getTipoUsuario())
                        && "activo".equalsIgnoreCase(usuario.getEstadoUsuario())
                )
                .map(usuario -> Map.<String, Object>of(
                        "idUsuario", usuario.getIdUsuario(),
                        "nombre", usuario.getNombre()
                ))
                .toList();
    }
}
