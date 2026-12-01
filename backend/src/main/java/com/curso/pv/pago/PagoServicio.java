package com.curso.pv.pago;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.security.UsuarioActual;
import com.curso.pv.venta.VentaRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PagoServicio {

    private static final Logger log = LoggerFactory.getLogger(PagoServicio.class);

    // Mitigacion V-03: credenciales obtenidas por configuracion externa, nunca hardcodeadas
    @Value("${app.pasarela-api-key:}")
    private String apiKey;

    @Value("${app.pasarela-secret:}")
    private String apiSecret;

    private final PagoRepositorio pagos;
    private final PagoConsultasInseguras consultas;
    private final VentaRepositorio ventas;
    private final ServicioAuditoria auditoria;
    private final UsuarioActual usuarioActual;

    public PagoServicio(PagoRepositorio pagos,
                        PagoConsultasInseguras consultas,
                        VentaRepositorio ventas,
                        ServicioAuditoria auditoria,
                        UsuarioActual usuarioActual) {
        this.pagos = pagos;
        this.consultas = consultas;
        this.ventas = ventas;
        this.auditoria = auditoria;
        this.usuarioActual = usuarioActual;
    }

    @Transactional
    public Map<String, Object> procesar(Map<String, Object> datos) {
        Map<String, Object> respuesta = new HashMap<>();

        Long ventaId = Long.valueOf(String.valueOf(datos.get("ventaId")));
        String metodo = (String) datos.getOrDefault("metodo", "TARJETA");
        String titular = (String) datos.get("titular");
        String numeroTarjeta = (String) datos.get("numeroTarjeta");
        String vencimiento = (String) datos.get("fechaVencimiento");

        String tarjetaEnmascarada = enmascararTarjeta(numeroTarjeta);

        // Mitigacion V-03: nunca escribir PAN, CVV ni credenciales de pasarela en logs
        log.info("Procesando pago ventaId={} metodo={} tarjeta={}", ventaId, metodo, tarjetaEnmascarada);

        BigDecimal monto = datos.get("monto") != null
                ? new BigDecimal(String.valueOf(datos.get("monto")))
                : BigDecimal.ZERO;

        Pago pago = new Pago();
        pago.setVentaId(ventaId);
        pago.setMetodo(metodo);
        pago.setTitular(titular);
        pago.setNumeroTarjeta(tarjetaEnmascarada);
        // Mitigacion PCI-DSS: el CVV nunca se almacena en base de datos
        pago.setCvv(null);
        pago.setFechaVencimiento(vencimiento);
        pago.setMonto(monto);
        pago.setEstado("APROBADO");
        pago.setReferencia("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Pago guardado = pagos.save(pago);

        Map<String, Object> detalleAuditoria = Map.of(
                "ventaId", ventaId,
                "metodo", metodo,
                "monto", monto,
                "tarjeta", tarjetaEnmascarada,
                "referencia", guardado.getReferencia()
        );
        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "PAGO", "VENTA",
                ventaId, detalleAuditoria);

        respuesta.put("estado", guardado.getEstado());
        respuesta.put("referencia", guardado.getReferencia());
        respuesta.put("monto", guardado.getMonto());
        respuesta.put("numeroTarjeta", tarjetaEnmascarada);
        return respuesta;
    }

    @Transactional(readOnly = true)
    public List<Pago> listar() {
        return pagos.findAll();
    }

    @Transactional(readOnly = true)
    public List<Pago> porVenta(Long ventaId) {
        return pagos.findByVentaId(ventaId);
    }

    @Transactional(readOnly = true)
    public List<?> porTarjeta(String numero) {
        return consultas.porTarjeta(enmascararTarjeta(numero));
    }

    // Mitigacion V-03: no exponer apiKey ni apiSecret de la pasarela
    public Map<String, Object> configuracionPasarela() {
        Map<String, Object> configuracion = new HashMap<>();
        configuracion.put("endpoint", "https://api.pasarela-simulada.local/v1/cobros");
        configuracion.put("credencialesConfiguradas", apiKey != null && !apiKey.isBlank() && apiSecret != null && !apiSecret.isBlank());
        return configuracion;
    }

    public static String enmascararTarjeta(String numeroTarjeta) {
        if (numeroTarjeta == null || numeroTarjeta.isBlank()) {
            return null;
        }
        String soloDigitos = numeroTarjeta.replaceAll("\\D", "");
        if (soloDigitos.length() < 4) {
            return "****";
        }
        String ultimos4 = soloDigitos.substring(soloDigitos.length() - 4);
        return "****-****-****-" + ultimos4;
    }
}
