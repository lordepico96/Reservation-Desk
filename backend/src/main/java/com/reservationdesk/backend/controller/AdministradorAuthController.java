package com.reservationdesk.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.web.csrf.CsrfToken;
import jakarta.servlet.http.HttpServletRequest;
import com.reservationdesk.backend.dto.LoginAdministradorDTO;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@RestController
@RequestMapping("/api/v1/auth")
public class AdministradorAuthController {

    private final AuthenticationManager authenticationManager;
    private final CsrfTokenRepository csrfTokenRepository;

    private final SecurityContextRepository securityContextRepository;

    public AdministradorAuthController(
        AuthenticationManager authenticationManager,
        CsrfTokenRepository csrfTokenRepository,
        SecurityContextRepository securityContextRepository) {

    this.authenticationManager = authenticationManager;
    this.csrfTokenRepository = csrfTokenRepository;
    this.securityContextRepository = securityContextRepository;
}

    @PostMapping("/login")
    public ResponseEntity<String> iniciarSesion(
        @Valid @RequestBody LoginAdministradorDTO datos,
        HttpServletRequest request,
        HttpServletResponse response) {

    Authentication authentication;

    try {
    authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    datos.getCorreo(),
                    datos.getContrasena()
            )
    );
    } catch (AuthenticationException ex) {
    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body("Correo o contraseña incorrectos");
    }

    HttpSession sesion = request.getSession(true);
    request.changeSessionId();
    sesion.setMaxInactiveInterval(1800);

    CsrfAuthenticationStrategy estrategiaCsrf =
        new CsrfAuthenticationStrategy(csrfTokenRepository);

    estrategiaCsrf.onAuthentication(
        authentication,
        request,
        response
        );

    SecurityContext contexto = SecurityContextHolder.createEmptyContext();
    contexto.setAuthentication(authentication);
    SecurityContextHolder.setContext(contexto);

    securityContextRepository.saveContext(
        contexto,
        request,
        response
);

    return ResponseEntity.ok("Inicio de sesión exitoso");
    }
    
    @GetMapping("/csrf")
    public ResponseEntity<?> obtenerTokenCsrf(
        HttpServletRequest request) {

    CsrfToken token = (CsrfToken) request.getAttribute(
            CsrfToken.class.getName()
    );

    if (token == null) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("No se pudo obtener el token CSRF");
    }

    // Forzar la generación del token diferido
    String valorToken = token.getToken();

    return ResponseEntity.ok(
            java.util.Map.of(
                    "headerName", token.getHeaderName(),
                    "parameterName", token.getParameterName(),
                    "token", valorToken
            )
    );
    }


    @GetMapping("/me")
    public ResponseEntity<String> obtenerAdministradorActual(
        @AuthenticationPrincipal UserDetails administrador) {

    if (administrador == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("No hay una sesión activa");
    }

    return ResponseEntity.ok(administrador.getUsername());
    }
}