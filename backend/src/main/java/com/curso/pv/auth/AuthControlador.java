package com.curso.pv.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private static final Logger log = LoggerFactory.getLogger(AuthControlador.class);

    private final AuthenticationManager authenticationManager;
    private final HttpSessionSecurityContextRepository contextoRepositorio;
    private final AuthServicio servicio;

    public AuthControlador(AuthenticationManager authenticationManager,
                           HttpSessionSecurityContextRepository contextoRepositorio,
                           AuthServicio servicio) {
        this.authenticationManager = authenticationManager;
        this.contextoRepositorio = contextoRepositorio;
        this.servicio = servicio;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales, HttpServletRequest request) {
        String username = credenciales.get("username");
        String password = credenciales.get("password");

        // Mitigacion V-03: nunca registrar contrasenas en los logs
        log.info("Intento de login username={}", username);

        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        // Mitigacion de Session Fixation: invalidar sesion previa y generar una nueva
        HttpSession sesionPrevia = request.getSession(false);
        if (sesionPrevia != null) {
            sesionPrevia.invalidate();
        }
        request.getSession(true);

        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        contextoRepositorio.saveContext(contexto, request, null);

        // Mitigacion V-03: no exponer credenciales, principal interno ni sessionId
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("mensaje", "Sesion iniciada");
        cuerpo.put("username", autenticacion.getName());
        cuerpo.put("autoridades", autenticacion.getAuthorities());
        return ResponseEntity.ok(cuerpo);
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Map<String, String> datos, HttpServletRequest request) {
        return ResponseEntity.ok(servicio.registrar(datos, request));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        // Mitigacion: invalidar completamente la sesion en servidor
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("mensaje", "Sesion cerrada"));
    }

    @GetMapping("/yo")
    public ResponseEntity<?> yo() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "No hay sesion activa"));
        }
        return ResponseEntity.ok(Map.of(
                "username", autenticacion.getName(),
                "autoridades", autenticacion.getAuthorities()
        ));
    }

    @GetMapping("/sesion")
    public ResponseEntity<?> infoSesion() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Endpoint deshabilitado por politicas de seguridad"));
    }

    @PostMapping("/fijar-sesion")
    public ResponseEntity<?> fijarSesion(@RequestParam(required = false) String sessionId) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "La fijacion manual de sesiones esta prohibida"));
    }
}
