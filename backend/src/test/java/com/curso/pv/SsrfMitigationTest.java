package com.curso.pv;

import com.curso.pv.integracion.IntegracionControlador;
import com.curso.pv.integracion.IntegracionServicio;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class SsrfMitigationTest {

    private final IntegracionServicio servicio = new IntegracionServicio();
    private final IntegracionControlador controlador = new IntegracionControlador(servicio);

    @Test
    void debeBloquearAccesoALocalhostYServiciosInternos() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("http://localhost:8080/api/salud"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("http://127.0.0.1:3306/"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("http://169.254.169.254/latest/meta-data/"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("file:///etc/passwd"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("https://attacker.example.com/hook"));
    }

    @Test
    void controladorDebeResponder400ParaUrlSsrfY403ParaEscaneoDePuertos() {
        var resSsrf = controlador.consultar("http://localhost:8080/api/salud");
        assertEquals(HttpStatus.BAD_REQUEST, resSsrf.getStatusCode());

        var resScan = controlador.verificar("mysql", 3306);
        assertEquals(HttpStatus.FORBIDDEN, resScan.getStatusCode());
    }

    @Test
    void debeRechazarRutasYQueryStringsNoConfigurados() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("https://api.github.com/repos/attacker/path"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.validarUrlPermitida("https://api.exchangerate-api.com/v4/latest/USD?host=localhost"));
    }

    @Test
    void debeDeshabilitarPostExternoArbitrario() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.enviarPost("https://api.github.com/", java.util.Map.of("dato", "prueba")));
    }
}
