package com.curso.pv;

import com.curso.pv.auth.AuthServicio;
import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.pago.Pago;
import com.curso.pv.pago.PagoConsultasInseguras;
import com.curso.pv.pago.PagoRepositorio;
import com.curso.pv.pago.PagoServicio;
import com.curso.pv.security.CodificadorEnClaro;
import com.curso.pv.security.UsuarioActual;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import com.curso.pv.usuario.UsuarioRepositorio;
import com.curso.pv.venta.VentaRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CryptographicMitigationTest {

    @Test
    void codificadorDebeUsarBCryptYRechazarTextoPlano() {
        CodificadorEnClaro encoder = new CodificadorEnClaro();
        String hash = encoder.encode("MiClaveSegura123!");

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2"), "El hash debe generarse con BCrypt");
        assertNotEquals("MiClaveSegura123!", hash);
        assertTrue(encoder.matches("MiClaveSegura123!", hash));
        assertFalse(encoder.matches("admin", "admin"), "No debe aceptar contrasenas almacenadas en texto plano");
    }

    @Test
    void registroDebeHashearContrasenaYForzarRolVendedor() {
        UsuarioRepositorio repo = mock(UsuarioRepositorio.class);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        UsuarioConsultasInseguras consultas = mock(UsuarioConsultasInseguras.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);

        AuthServicio servicio = new AuthServicio(repo, consultas, auditoria);
        Map<String, Object> res = servicio.registrar(
                Map.of("username", "nuevo", "password", "ClaveFuerte2026!", "rol", "ADMIN"),
                mock(HttpServletRequest.class));

        Usuario guardado = (Usuario) res.get("usuario");
        assertNotNull(guardado);
        assertEquals("VENDEDOR", guardado.getRol(), "No debe permitir auto-asignarse rol ADMIN");
        assertTrue(guardado.getPassword().startsWith("$2"), "La contrasena debe guardarse hasheada con BCrypt");
    }

    @Test
    void pagoServicioDebeEnmascararPanYNoExponerCvvNiApiKey() {
        PagoRepositorio pagos = mock(PagoRepositorio.class);
        when(pagos.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        PagoServicio servicio = new PagoServicio(
                pagos,
                mock(PagoConsultasInseguras.class),
                mock(VentaRepositorio.class),
                mock(ServicioAuditoria.class),
                mock(UsuarioActual.class));

        Map<String, Object> res = servicio.procesar(Map.of(
                "ventaId", 1,
                "metodo", "TARJETA",
                "titular", "Maria Gomez",
                "numeroTarjeta", "4111111111114242",
                "cvv", "999",
                "monto", "150.00"
        ));

        assertEquals("****-****-****-4242", res.get("numeroTarjeta"));
        assertFalse(res.containsKey("cvv"));
        assertFalse(res.containsKey("apiKeyUtilizada"));
        assertFalse(servicio.configuracionPasarela().containsKey("apiKey"));
        assertFalse(servicio.configuracionPasarela().containsKey("apiSecret"));
    }

    @Test
    void pagoDebeEnmascararPanDeRegistrosExistentesAlSerializarse() {
        Pago pagoExistente = new Pago();
        pagoExistente.setNumeroTarjeta("4111111111111111");

        assertEquals("****-****-****-1111", pagoExistente.getNumeroTarjeta());
        assertNotEquals("4111111111111111", pagoExistente.getNumeroTarjeta());
    }
}
