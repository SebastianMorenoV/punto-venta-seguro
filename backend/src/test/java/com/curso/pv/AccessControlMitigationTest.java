package com.curso.pv;

import com.curso.pv.config.Configuracion;
import com.curso.pv.config.ConfiguracionConsultasInseguras;
import com.curso.pv.config.ConfiguracionControlador;
import com.curso.pv.config.ConfiguracionRepositorio;
import com.curso.pv.security.UsuariosDetailsService;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccessControlMitigationTest {

    @Test
    void diagnosticoNoDebeExponerVariablesDeEntornoNiCredencialesBD() {
        ConfiguracionRepositorio repo = mock(ConfiguracionRepositorio.class);
        ConfiguracionConsultasInseguras consultas = mock(ConfiguracionConsultasInseguras.class);
        ConfiguracionControlador controlador = new ConfiguracionControlador(repo, consultas);

        Map<String, Object> respuesta = controlador.diagnostico();

        assertFalse(respuesta.containsKey("variablesEntorno"));
        assertFalse(respuesta.containsKey("conexionBaseDatos"));
        assertFalse(respuesta.containsKey("configuracionSecreta"));
        assertEquals("operativo", respuesta.get("estado"));
    }

    @Test
    void configuracionDebeEnmascararClavesSensibles() {
        Configuracion secreta = new Configuracion();
        secreta.setClave("jwt.secret");
        secreta.setValor("super-secreto");
        secreta.setCategoria("SEGURIDAD");

        ConfiguracionRepositorio repo = mock(ConfiguracionRepositorio.class);
        when(repo.findAll()).thenReturn(List.of(secreta));
        ConfiguracionControlador controlador = new ConfiguracionControlador(repo, mock(ConfiguracionConsultasInseguras.class));

        List<Map<String, Object>> lista = controlador.listar();
        assertEquals("********", lista.get(0).get("valor"));
        assertEquals(HttpStatus.FORBIDDEN, controlador.variables("todos").getStatusCode());
    }

    @Test
    void usuarioInactivoDebeQuedarDeshabilitadoEnSpringSecurity() {
        Usuario inactivo = new Usuario();
        inactivo.setUsername("exempleado");
        inactivo.setPassword("hash");
        inactivo.setRol("VENDEDOR");
        inactivo.setActivo(false);

        UsuarioConsultasInseguras consultas = mock(UsuarioConsultasInseguras.class);
        when(consultas.porUsername("exempleado")).thenReturn(inactivo);

        UsuariosDetailsService service = new UsuariosDetailsService(consultas);
        UserDetails details = service.loadUserByUsername("exempleado");

        assertFalse(details.isEnabled(), "Un usuario inactivo no debe poder autenticarse");
    }
}
