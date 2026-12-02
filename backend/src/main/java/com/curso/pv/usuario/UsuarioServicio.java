package com.curso.pv.usuario;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.security.CodificadorEnClaro;
import com.curso.pv.security.UsuarioActual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class UsuarioServicio {

    private final UsuarioRepositorio repositorio;
    private final UsuarioConsultasInseguras consultas;
    private final ServicioAuditoria auditoria;
    private final UsuarioActual usuarioActual;

    public UsuarioServicio(UsuarioRepositorio repositorio,
                           UsuarioConsultasInseguras consultas,
                           ServicioAuditoria auditoria,
                           UsuarioActual usuarioActual) {
        this.repositorio = repositorio;
        this.consultas = consultas;
        this.auditoria = auditoria;
        this.usuarioActual = usuarioActual;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public List<?> buscar(String texto) {
        return consultas.buscar(texto);
    }

    @Transactional(readOnly = true)
    public List<?> porRol(String rol) {
        return consultas.porRol(rol);
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repositorio.findById(id).orElse(null);
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        usuario.setPassword(CodificadorEnClaro.hash(usuario.getPassword()));
        Usuario guardado = repositorio.save(usuario);
        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "CREAR", "USUARIO",
                guardado.getId(), Map.of("username", guardado.getUsername(), "rol", guardado.getRol()));
        return guardado;
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario existente = repositorio.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        existente.setUsername(datos.getUsername());
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            existente.setPassword(CodificadorEnClaro.hash(datos.getPassword()));
        }
        existente.setNombre(datos.getNombre());
        existente.setEmail(datos.getEmail());
        existente.setRol(datos.getRol());
        existente.setActivo(datos.getActivo());
        Usuario guardado = repositorio.save(existente);
        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "ACTUALIZAR", "USUARIO",
                id, Map.of("username", guardado.getUsername(), "rol", guardado.getRol()));
        return guardado;
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.deleteById(id);
        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "ELIMINAR", "USUARIO", id, Map.of("id", id));
    }

    @Transactional
    public void cambiarPassword(Long id, String nuevaPassword) {
        Usuario usuario = repositorio.findById(id).orElse(null);
        if (usuario == null || nuevaPassword == null || nuevaPassword.isBlank()) {
            return;
        }
        usuario.setPassword(CodificadorEnClaro.hash(nuevaPassword));
        repositorio.save(usuario);
        // Mitigacion V-03: no se registra la nueva contrasena en logs ni en auditoria
        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "CAMBIAR_PASSWORD", "USUARIO",
                id, Map.of("id", id, "evento", "password_actualizado"));
    }
}
