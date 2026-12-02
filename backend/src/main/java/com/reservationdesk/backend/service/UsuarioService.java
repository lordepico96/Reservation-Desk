
package com.reservationdesk.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservationdesk.backend.dto.CrearUsuarioDTO;
import com.reservationdesk.backend.dto.RegistroCeladorDTO;
import com.reservationdesk.backend.dto.ActualizarUsuarioDTO;
import com.reservationdesk.backend.entity.Usuario;
import com.reservationdesk.backend.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // ==========================================
    // CONSULTAR USUARIOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuarioPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    // ==========================================
    // CREAR CELADOR DESDE ADMINISTRACIÓN
    // ==========================================

    @Transactional
    public Usuario crearUsuario(CrearUsuarioDTO datos) {

        String tipo = datos.getTipoUsuario()
                .trim()
                .toLowerCase();

        if (!"celador".equals(tipo)) {
            throw new IllegalArgumentException(
                    "Este formulario solo permite crear celadores"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setTelefono(datos.getTelefono());
        usuario.setCorreo(datos.getCorreo());

        usuario.setTipoUsuario("celador");
        usuario.setEstadoUsuario("activo");
        usuario.setContrasena(null);

        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // REGISTRO PROVISIONAL DE CELADORES
    // ==========================================

    @Transactional
    public Usuario registrarCeladorProvisional(
            RegistroCeladorDTO datos) {

        Usuario celador = new Usuario();

        celador.setNombre(datos.getNombre().trim());
        celador.setTelefono(datos.getTelefono());
        celador.setCorreo(datos.getCorreo());

        celador.setTipoUsuario("celador");
        celador.setEstadoUsuario("activo");
        celador.setContrasena(null);

        return usuarioRepository.save(celador);
    }

    // ==========================================
    // GUARDAR CAMBIOS DE USUARIO
    // ==========================================

    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {

        if (usuario.getIdUsuario() == null ||
                !usuarioRepository.existsById(
                        usuario.getIdUsuario())) {

            throw new IllegalArgumentException(
                    "El usuario que intenta actualizar no existe"
            );
        }

        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // ACTUALIZAR DATOS DE UN CELADOR
    // ==========================================

    @Transactional
    public Usuario actualizarUsuario(
            Integer id,
            ActualizarUsuarioDTO datos) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario que intenta actualizar no existe"
                ));

        // Este formulario solamente permite editar celadores
        if (!"celador".equalsIgnoreCase(usuario.getTipoUsuario())) {
            throw new IllegalArgumentException(
                    "Este formulario solamente permite editar celadores"
            );
        }

        usuario.setNombre(datos.getNombre().trim());
        usuario.setTelefono(datos.getTelefono());
        usuario.setCorreo(datos.getCorreo());

        return usuarioRepository.save(usuario);
    }

        
    // ==========================================
    // HABILITAR O DESHABILITAR CELADOR
    // ==========================================

    @Transactional
    public Usuario cambiarEstadoCelador(
            Integer id,
            String nuevoEstado) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"
                ));

        if (!"celador".equalsIgnoreCase(usuario.getTipoUsuario())) {
            throw new IllegalArgumentException(
                    "Esta operación solamente permite gestionar celadores"
            );
        }

        if (!"activo".equalsIgnoreCase(nuevoEstado)
                && !"inactivo".equalsIgnoreCase(nuevoEstado)) {
            throw new IllegalArgumentException(
                    "El estado debe ser activo o inactivo"
            );
        }

        // Los celadores pendientes deben pasar por aprobación
        if ("pendiente".equalsIgnoreCase(usuario.getEstadoUsuario())) {
            throw new IllegalArgumentException(
                    "El celador está pendiente de aprobación"
            );
        }

        usuario.setEstadoUsuario(nuevoEstado.toLowerCase());

        return usuarioRepository.save(usuario);
    }


}