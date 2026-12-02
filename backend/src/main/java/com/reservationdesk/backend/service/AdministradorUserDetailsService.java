package com.reservationdesk.backend.service;

import com.reservationdesk.backend.entity.Usuario;
import com.reservationdesk.backend.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class AdministradorUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public AdministradorUserDetailsService(
            UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        if (correo == null || correo.isBlank()) {
            throw new UsernameNotFoundException(
                    "Credenciales inválidas"
            );
        }

        Usuario administrador = usuarioRepository
                .findByCorreoIgnoreCase(correo.trim())
                .filter(usuario ->
                        "admin".equalsIgnoreCase(usuario.getTipoUsuario()))
                .filter(usuario ->
                        "activo".equalsIgnoreCase(usuario.getEstadoUsuario()))
                .filter(usuario ->
                        usuario.getContrasena() != null
                        && !usuario.getContrasena().isBlank())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Credenciales inválidas"
                        )
                );

        return User.withUsername(administrador.getCorreo())
                .password(administrador.getContrasena())
                .roles("ADMIN")
                .build();
    }
}