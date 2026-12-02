
package com.reservationdesk.backend.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.reservationdesk.backend.service.DispositivoAutorizadoService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class DispositivoAuthenticationFilter
        extends OncePerRequestFilter {

    private final DispositivoAutorizadoService dispositivoService;

    public DispositivoAuthenticationFilter(
            DispositivoAutorizadoService dispositivoService) {

        this.dispositivoService = dispositivoService;
    }

    // ==========================================
    // 1. IDENTIFICAR RUTAS DE PORTERÍA
    // ==========================================

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        // Obtener la ruta de la solicitud
        String ruta = request.getRequestURI()
                .substring(request.getContextPath().length());

        // Identificar si existe una credencial de dispositivo
        boolean tieneDispositivo =
                request.getHeader("X-Device-ID") != null;

        // Módulo de celadores
        boolean rutaCeladores =
                ruta.startsWith("/api/v1/celadores/");

        // Módulo de residentes: solo consultas
        boolean rutaResidentes =
                "GET".equals(request.getMethod())
                && (ruta.equals("/api/v1/residentes")
                || ruta.startsWith("/api/v1/residentes/"))
                && tieneDispositivo;

        // Módulo de paquetería
        boolean rutaEnvios =
                (ruta.equals("/api/v1/envios")
                || ruta.startsWith("/api/v1/envios/"))
                && tieneDispositivo;

        // Módulo de correspondencia
        boolean rutaCorrespondencia =
                (ruta.equals("/api/v1/correspondencia")
                || ruta.startsWith("/api/v1/correspondencia/"))
                && tieneDispositivo;

        // Módulo de entregas
        boolean rutaEntregas =
                (ruta.equals("/api/v1/entregas")
                || ruta.startsWith("/api/v1/entregas/"))
                && tieneDispositivo;

        // Módulo de notificaciones
        boolean rutaNotificaciones =
                (ruta.equals("/api/v1/notificaciones")
                || ruta.startsWith("/api/v1/notificaciones/"))
                && tieneDispositivo;

        // Módulo de historial: solo consultas
        boolean rutaHistorial =
                "GET".equals(request.getMethod())
                && ruta.equals("/api/v1/historial")
                && tieneDispositivo;

        // Módulo de inicio y estadísticas
        boolean rutaInicio =
                "GET".equals(request.getMethod())
                && ruta.equals("/api/v1/inicio/estadisticas")
                && tieneDispositivo;

        return !(rutaCeladores
                || rutaResidentes
                || rutaEnvios
                || rutaCorrespondencia
                || rutaEntregas
                || rutaNotificaciones
                || rutaHistorial
                || rutaInicio);
    }

    // ==========================================
    // 2. AUTENTICAR DISPOSITIVO
    // ==========================================

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String identificador =
                request.getHeader("X-Device-ID");

        String credencial =
                request.getHeader("X-Device-Key");

        boolean autorizado =
                dispositivoService.verificarDispositivo(
                        identificador,
                        credencial
                );

        if (!autorizado) {

            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    "{\"mensaje\":\"Dispositivo no autorizado\"}"
            );

            return;
        }

        // ==========================================
        // 3. CREAR AUTENTICACIÓN DE PORTERÍA
        // ==========================================

        var permisos = List.of(
                new SimpleGrantedAuthority("ROLE_PORTERIA")
        );

        var autenticacion =
                new UsernamePasswordAuthenticationToken(
                        identificador,
                        null,
                        permisos
                );

        SecurityContext contexto =
                SecurityContextHolder.createEmptyContext();

        contexto.setAuthentication(autenticacion);

        // ==========================================
        // 4. CONSERVAR Y RESTAURAR EL CONTEXTO
        // ==========================================

        SecurityContext contextoAnterior =
                SecurityContextHolder.getContext();

        try {

            SecurityContextHolder.setContext(contexto);

            filterChain.doFilter(request, response);

        } finally {

            SecurityContextHolder.setContext(contextoAnterior);
        }
    }
}
