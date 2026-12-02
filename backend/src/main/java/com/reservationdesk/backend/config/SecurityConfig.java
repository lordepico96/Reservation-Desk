package com.reservationdesk.backend.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    // ==========================================
    // 1. CONFIGURACIÓN PRINCIPAL DE SEGURIDAD
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DispositivoAuthenticationFilter dispositivoAuthenticationFilter)
            throws Exception {

        http

            // ======================================
            // PROTECCIÓN CSRF ACTIVA
            // ======================================

            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository())
                .csrfTokenRequestHandler(
                    new CsrfTokenRequestAttributeHandler()
                )
            )

            // Autenticación administrativa en sesión HTTP
            .securityContext(context -> context
                .securityContextRepository(securityContextRepository())
            )

            // ======================================
            // PERMISOS DE ACCESO
            // ======================================

            .authorizeHttpRequests(auth -> auth

                // Endpoint de salud
                .requestMatchers(
                    "/api/v1/health"
                ).permitAll()

                // Obtener token CSRF
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/auth/csrf"
                ).permitAll()

                // Inicio de sesión del administrador
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/auth/login"
                ).permitAll()

                // ==================================
                // MÓDULO DE CELADORES
                // ==================================

                // Seleccionar celador
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/celadores/seleccionar"
                ).hasRole("PORTERIA")

                // Consultar celador seleccionado
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/celadores/actual"
                ).hasRole("PORTERIA")

                // Listar celadores disponibles
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/celadores/disponibles"
                ).hasRole("PORTERIA")

                // ==================================
                // REGISTRO PROVISIONAL
                // ==================================

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/usuarios/registro-provisional"
                ).permitAll()

                // ==================================
                // MÓDULO DE RESIDENTES
                // ==================================

                // Administradores y portería pueden consultar
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/residentes",
                    "/api/v1/residentes/**"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Solo el administrador puede registrar
                // y actualizar residentes
                .requestMatchers(
                    "/api/v1/residentes",
                    "/api/v1/residentes/**"
                ).hasRole("ADMIN")

                // ==================================
                // MÓDULO DE PAQUETERÍA
                // ==================================

                // Solo portería puede registrar paquetes
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/envios/paquetes"
                ).hasRole("PORTERIA")

                // Administradores y portería pueden
                // consultar los paquetes registrados
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/envios/paquetes",
                    "/api/v1/envios/paquetes/**"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear operaciones no definidas
                // dentro del módulo de envíos
                .requestMatchers(
                    "/api/v1/envios",
                    "/api/v1/envios/**"
                ).denyAll()

                // ==================================
                // MÓDULO DE CORRESPONDENCIA
                // ==================================

                // Solo portería puede registrar
                // correspondencia individual y masiva
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/correspondencia/individual",
                    "/api/v1/correspondencia/masiva"
                ).hasRole("PORTERIA")

                // Administradores y portería pueden
                // consultar la correspondencia registrada
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/correspondencia",
                    "/api/v1/correspondencia/**"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear operaciones no definidas
                // dentro del módulo de correspondencia
                .requestMatchers(
                    "/api/v1/correspondencia",
                    "/api/v1/correspondencia/**"
                ).denyAll()

                // ==================================
                // MÓDULO DE ENTREGAS
                // ==================================

                // Solo portería puede registrar entregas
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/entregas/paquetes/qr",
                    "/api/v1/entregas/paquetes/manual",
                    "/api/v1/entregas/correspondencia"
                ).hasRole("PORTERIA")

                // Administradores y portería pueden
                // consultar las entregas registradas
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/entregas",
                    "/api/v1/entregas/**"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear operaciones no definidas
                // dentro del módulo de entregas
                .requestMatchers(
                    "/api/v1/entregas",
                    "/api/v1/entregas/**"
                ).denyAll()

                // ==================================
                // MÓDULO DE NOTIFICACIONES
                // ==================================

                // Solo portería puede actualizar el estado
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/v1/notificaciones/*/estado"
                ).hasRole("PORTERIA")

                // Administradores y portería pueden consultar
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/notificaciones",
                    "/api/v1/notificaciones/**"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear operaciones no definidas
                .requestMatchers(
                    "/api/v1/notificaciones",
                    "/api/v1/notificaciones/**"
                ).denyAll()

                // ==================================
                // MÓDULO DE HISTORIAL
                // ==================================

                // Administradores y portería pueden consultar
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/historial"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear modificaciones del historial
                .requestMatchers(
                    "/api/v1/historial",
                    "/api/v1/historial/**"
                ).denyAll()

                // ==================================
                // MÓDULO DE INICIO Y ESTADÍSTICAS
                // ==================================

                // Administradores y portería pueden consultar
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/inicio/estadisticas"
                ).hasAnyRole("ADMIN", "PORTERIA")

                // Bloquear operaciones no definidas
                .requestMatchers(
                    "/api/v1/inicio",
                    "/api/v1/inicio/**"
                ).denyAll()

                // ==================================
                // ADMINISTRACIÓN EXCLUSIVA
                // ==================================

                .requestMatchers(
                    "/api/v1/usuarios",
                    "/api/v1/usuarios/**",
                    "/api/v1/admin/dispositivos",
                    "/api/v1/admin/dispositivos/**"
                ).hasRole("ADMIN")

                // Los demás endpoints requieren autenticación
                .anyRequest().authenticated()
            )

            // Desactivar formulario tradicional
            .formLogin(form -> form.disable())

            // ======================================
            // CIERRE DE SESIÓN ADMINISTRATIVA
            // ======================================

            .logout(logout -> logout

                // Endpoint de cierre de sesión
                .logoutUrl("/api/v1/auth/logout")

                // Invalidar la sesión HTTP
                .invalidateHttpSession(true)

                // Eliminar la autenticación
                .clearAuthentication(true)

                // Eliminar las cookies de sesión y CSRF
                .deleteCookies("JSESSIONID", "XSRF-TOKEN")

                // Responder 200 OK sin redireccionar.
                // Angular se encarga de regresar al login.
                .logoutSuccessHandler(
                    (request, response, authentication) -> {
                        response.setStatus(200);
                    }
                )
            );

        // ==========================================
        // 2. FILTRO DE DISPOSITIVOS
        // ==========================================

        http.addFilterAfter(
                dispositivoAuthenticationFilter,
                SecurityContextHolderFilter.class
        );

        return http.build();
    }

    // ==========================================
    // 3. CIFRADO DE CONTRASEÑAS
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // 4. REPOSITORIO CSRF
    // ==========================================

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }

    // ==========================================
    // 5. AUTENTICACIÓN ADMINISTRATIVA
    // ==========================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    // ==========================================
    // 6. PERSISTENCIA DE SESIÓN
    // ==========================================

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // ==========================================
    // 7. EVITAR DOBLE EJECUCIÓN DEL FILTRO
    // ==========================================

    @Bean
    public FilterRegistrationBean<DispositivoAuthenticationFilter>
            dispositivoFilterRegistration(
                    DispositivoAuthenticationFilter filtro) {

        FilterRegistrationBean<DispositivoAuthenticationFilter> registro =
                new FilterRegistrationBean<>(filtro);

        registro.setEnabled(false);

        return registro;
    }
}