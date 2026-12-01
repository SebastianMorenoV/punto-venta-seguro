package com.curso.pv;

import com.curso.pv.common.ManejadorGlobalDeErrores;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MisconfigurationMitigationTest {

    @Test
    void manejadorGlobalNoDebeExponerStackTraceNiClaseInterna() {
        ManejadorGlobalDeErrores manejador = new ManejadorGlobalDeErrores();
        var respuesta = manejador.manejar(new RuntimeException("Detalle SQL interno sensible"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        Map<String, Object> cuerpo = respuesta.getBody();
        assertNotNull(cuerpo);
        assertFalse(cuerpo.containsKey("stackTrace"));
        assertFalse(cuerpo.containsKey("causa"));
        assertEquals("Error interno del servidor", cuerpo.get("error"));
    }

    @Test
    void applicationYmlNoDebeContenerSecretosHardcodeadosNiStackTraceActivo() throws Exception {
        String yml = Files.readString(Path.of("src/main/resources/application.yml"));

        assertTrue(yml.contains("include-stacktrace: never"));
        assertTrue(yml.contains("http-only: true"));
        assertFalse(yml.contains("root123"), "No debe contener password de BD hardcodeado");
        assertFalse(yml.contains("s3cr3t-pasarela"), "No debe contener secreto de pasarela hardcodeado");
        assertFalse(yml.contains("correo-admin-2024"), "No debe contener password SMTP hardcodeado");
    }
}
