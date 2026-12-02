package com.reservationdesk.backend.service;

import com.reservationdesk.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdministradorAuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministradorAuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

public boolean validarCredenciales(String correo, String contrasena) {

    if (correo == null || contrasena == null) {
        return false;
    }

    return usuarioRepository.findByCorreoIgnoreCase(correo.trim())
            .filter(usuario -> "admin".equalsIgnoreCase(usuario.getTipoUsuario()))
            .filter(usuario -> "activo".equalsIgnoreCase(usuario.getEstadoUsuario()))
            .filter(usuario -> usuario.getContrasena() != null)
            .map(usuario -> passwordEncoder.matches(
                    contrasena, usuario.getContrasena()))
            .orElse(false);
    }
}