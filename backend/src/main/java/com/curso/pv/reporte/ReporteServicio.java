package com.curso.pv.reporte;

import com.curso.pv.venta.Venta;
import com.curso.pv.venta.VentaRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteServicio {

    private static final Logger log = LoggerFactory.getLogger(ReporteServicio.class);

    private final VentaRepositorio ventas;
    private final DataSource dataSource;

    public ReporteServicio(VentaRepositorio ventas, DataSource dataSource) {
        this.ventas = ventas;
        this.dataSource = dataSource;
    }

    /**
     * Consulta parametrizada con PreparedStatement (mitigacion V-01 / CWE-89).
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> ventasPorPeriodo(String desde, String hasta, String estado) {
        List<Map<String, Object>> resultado = new ArrayList<>();

        String sql = "SELECT v.id, v.folio, v.total, v.estado, v.creada_en "
                + "FROM ventas v "
                + "WHERE v.creada_en >= ? AND v.creada_en <= ? AND v.estado = ? "
                + "ORDER BY v.creada_en DESC";

        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, desde);
            ps.setString(2, hasta);
            ps.setString(3, estado);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("id", rs.getLong("id"));
                    fila.put("folio", rs.getString("folio"));
                    fila.put("total", rs.getBigDecimal("total"));
                    fila.put("estado", rs.getString("estado"));
                    fila.put("fecha", rs.getTimestamp("creada_en"));
                    resultado.add(fila);
                }
            }
        } catch (Exception error) {
            log.error("Error al consultar ventas por periodo", error);
            Map<String, Object> fallo = new HashMap<>();
            fallo.put("error", "No se pudo generar el reporte de ventas");
            resultado.add(fallo);
        }

        return resultado;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> resumen() {
        Map<String, Object> resumen = new HashMap<>();
        List<Venta> todas = ventas.findAll();

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal anuladas = BigDecimal.ZERO;
        for (Venta venta : todas) {
            if ("ANULADA".equals(venta.getEstado())) {
                anuladas = anuladas.add(venta.getTotal());
            } else {
                total = total.add(venta.getTotal());
            }
        }

        resumen.put("cantidadVentas", todas.size());
        resumen.put("totalVendido", total);
        resumen.put("totalAnulado", anuladas);
        return resumen;
    }

    /**
     * Consulta parametrizada + escape HTML con HtmlUtils.htmlEscape (mitiga SQLi y XSS).
     */
    @Transactional(readOnly = true)
    public String exportarHtml(String nombreCliente, String estado) {
        String clienteSeguro = HtmlUtils.htmlEscape(nombreCliente != null ? nombreCliente : "Todos");
        String estadoSeguro = HtmlUtils.htmlEscape(estado != null ? estado : "COMPLETADA");

        StringBuilder html = new StringBuilder();
        html.append("<h2>Reporte de ventas</h2>");
        html.append("<p>Filtro: cliente=").append(clienteSeguro).append(", estado=").append(estadoSeguro).append("</p>");
        html.append("<table border='1'><tr><th>Folio</th><th>Total</th><th>Estado</th></tr>");

        String sql = "SELECT folio, total, estado FROM ventas WHERE estado = ? ORDER BY creada_en DESC";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    html.append("<tr><td>").append(HtmlUtils.htmlEscape(String.valueOf(rs.getString("folio")))).append("</td>")
                            .append("<td>").append(HtmlUtils.htmlEscape(String.valueOf(rs.getBigDecimal("total")))).append("</td>")
                            .append("<td>").append(HtmlUtils.htmlEscape(String.valueOf(rs.getString("estado")))).append("</td></tr>");
                }
            }
        } catch (Exception error) {
            log.error("Error al exportar reporte HTML", error);
            html.append("<tr><td colspan='3'>Error al generar el reporte</td></tr>");
        }

        html.append("</table>");
        return html.toString();
    }

    /**
     * Consulta parametrizada + neutralizacion de formula injection en CSV.
     */
    @Transactional(readOnly = true)
    public String exportarCsv(String estado) {
        StringBuilder csv = new StringBuilder("folio,total,estado\n");

        String sql = "SELECT folio, total, estado FROM ventas WHERE estado = ? ORDER BY creada_en DESC";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    csv.append(escaparCsv(rs.getString("folio"))).append(",")
                            .append(escaparCsv(String.valueOf(rs.getBigDecimal("total")))).append(",")
                            .append(escaparCsv(rs.getString("estado"))).append("\n");
                }
            }
        } catch (Exception error) {
            log.error("Error al exportar reporte CSV", error);
            csv.append("ERROR,Error al generar el reporte,\n");
        }
        return csv.toString();
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor;
        if (!limpio.isEmpty() && "=+-@".indexOf(limpio.charAt(0)) >= 0) {
            limpio = "'" + limpio;
        }
        return "\"" + limpio.replace("\"", "\"\"") + "\"";
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> estructuraBaseDatos() {
        return List.of(Map.of("mensaje", "Endpoint restringido por politicas de seguridad"));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> ventasPorUsuario(Long usuarioId) {
        Map<String, Object> resultado = new HashMap<>();
        List<Venta> lista = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Venta venta : ventas.findAll()) {
            if (usuarioId.equals(venta.getUsuarioId())) {
                lista.add(venta);
                total = total.add(venta.getTotal());
            }
        }

        resultado.put("ventas", lista);
        resultado.put("total", total);
        resultado.put("generadoEn", LocalDateTime.now());
        return resultado;
    }
}
