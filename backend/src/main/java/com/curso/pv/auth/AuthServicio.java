package com.curso.pv.auth;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.security.CodificadorEnClaro;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import com.curso.pv.usuario.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServicio {

    private final UsuarioRepositorio usuarios;
    private final UsuarioConsultasInseguras consultas;
    private final ServicioAuditoria auditoria;

    public AuthServicio(UsuarioRepositorio usuarios,
                        UsuarioConsultasInseguras consultas,
                        ServicioAuditoria auditoria) {
        this.usuarios = usuarios;
        this.consultas = consultas;
        this.auditoria = auditoria;
    }

    @Transactional
    public Map<String, Object> registrar(Map<String, String> datos, HttpServletRequest request) {
        Map<String, Object> respuesta = new HashMap<>();

        String username = datos.get("username");
        String password = datos.get("password");

        if (username == null || username.isBlank() || password == null || password.length() < 8) {
            respuesta.put("error", "Faltan datos de registro o la contrasena debe tener al menos 8 caracteres");
            return respuesta;
        }

        Usuario existente = consultas.porUsername(username);
        if (existente != null) {
            respuesta.put("error", "El usuario ya existe");
            return respuesta;
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username.trim());
        // Mitigacion V-03: hash BCrypt con salt aleatorio
        usuario.setPassword(CodificadorEnClaro.hash(password));
        usuario.setNombre(datos.getOrDefault("nombre", username));
        usuario.setEmail(datos.get("email"));
        // Mitigacion de escalada de privilegios: el autorregistro siempre asigna rol minimo VENDEDOR
        usuario.setRol("VENDEDOR");
        usuario.setActivo(true);

        Usuario guardado = usuarios.save(usuario);

        // Mitigacion: no se registra la contrasena en auditoria
        Map<String, Object> detalleSeguro = Map.of(
                "username", guardado.getUsername(),
                "rol", guardado.getRol()
        );
        auditoria.registrar(guardado.getId(), guardado.getUsername(), "REGISTRO", "USUARIO",
                guardado.getId(), detalleSeguro, request);

        respuesta.put("mensaje", "Usuario registrado");
        respuesta.put("usuario", guardado);
        return respuesta;
    }
}
