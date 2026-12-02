
package com.reservationdesk.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservationdesk.backend.dto.ActualizarUsuarioDTO;
import com.reservationdesk.backend.dto.CrearUsuarioDTO;
import com.reservationdesk.backend.dto.RegistroCeladorDTO;
import com.reservationdesk.backend.entity.Usuario;
import com.reservationdesk.backend.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ==========================================
    // 1. LISTAR TODOS LOS USUARIOS
    // ==========================================

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    // ==========================================
    // 2. BUSCAR USUARIO POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarUsuarioPorId(
            @PathVariable Integer id) {

        return usuarioService.buscarUsuarioPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ==========================================
    // 3. CREAR CELADOR DESDE ADMINISTRACIÓN
    // ==========================================

    @PostMapping
    public ResponseEntity<?> crearUsuario(
            @Valid @RequestBody CrearUsuarioDTO datos) {

        try {
            Usuario usuario = usuarioService.crearUsuario(datos);

            return ResponseEntity.status(201).body(usuario);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 4. REGISTRAR CELADOR PROVISIONAL
    // ==========================================

    @PostMapping("/registro-provisional")
    public ResponseEntity<Usuario> registrarCeladorProvisional(
            @Valid @RequestBody RegistroCeladorDTO datos) {

        Usuario celador =
                usuarioService.registrarCeladorProvisional(datos);

        return ResponseEntity.status(201).body(celador);
    }

    // ==========================================
    // 5. APROBAR CELADOR PROVISIONAL
    // ==========================================

    @PatchMapping("/{id}/aprobar")
    public ResponseEntity<Usuario> aprobarCelador(
            @PathVariable Integer id) {

        Usuario usuario = usuarioService.buscarUsuarioPorId(id)
                .orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"celador".equalsIgnoreCase(usuario.getTipoUsuario())
                || !"pendiente".equalsIgnoreCase(
                        usuario.getEstadoUsuario())) {

            return ResponseEntity.badRequest().build();
        }

        usuario.setEstadoUsuario("activo");

        Usuario actualizado =
                usuarioService.guardarUsuario(usuario);

        return ResponseEntity.ok(actualizado);
    }

    // ==========================================
    // 6. ACTUALIZAR DATOS DE UN CELADOR
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarUsuarioDTO datos) {

        Usuario usuario = usuarioService.buscarUsuarioPorId(id)
                .orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"celador".equalsIgnoreCase(usuario.getTipoUsuario())) {
            return ResponseEntity.badRequest().build();
        }

        Usuario actualizado =
                usuarioService.actualizarUsuario(id, datos);

        return ResponseEntity.ok(actualizado);
    }

    // ==========================================
    // 7. DESHABILITAR CELADOR
    // ==========================================

    @PatchMapping("/{id}/deshabilitar")
    public ResponseEntity<?> deshabilitarCelador(
            @PathVariable Integer id) {

        Usuario usuario = usuarioService.buscarUsuarioPorId(id)
                .orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Usuario actualizado =
                    usuarioService.cambiarEstadoCelador(
                            id, "inactivo");

            return ResponseEntity.ok(actualizado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ==========================================
    // 8. HABILITAR CELADOR
    // ==========================================

    @PatchMapping("/{id}/habilitar")
    public ResponseEntity<?> habilitarCelador(
            @PathVariable Integer id) {

        Usuario usuario = usuarioService.buscarUsuarioPorId(id)
                .orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Usuario actualizado =
                    usuarioService.cambiarEstadoCelador(
                            id, "activo");

            return ResponseEntity.ok(actualizado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}