package com.curso.pv.venta;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MovimientoConsultasInseguras {

    private final ConsultasInseguras consultas;

    public MovimientoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String tipo, String desde) {
        String tipoVal = tipo == null ? "" : tipo.trim();
        String desdeVal = (desde == null || desde.isBlank()) ? "1970-01-01" : desde.trim();
        String sql = "SELECT * FROM movimientos_inventario "
                + "WHERE (:tipo = '' OR tipo = :tipo) "
                + "AND registrado_en >= :desde "
                + "ORDER BY registrado_en DESC";
        return consultas.ejecutarParametrizada(sql, MovimientoInventario.class,
                Map.of("tipo", tipoVal, "desde", desdeVal));
    }
}
