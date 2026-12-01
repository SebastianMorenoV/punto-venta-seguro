package com.curso.pv.venta;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class VentaConsultasInseguras {

    private final ConsultasInseguras consultas;

    public VentaConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String estado, String desde) {
        String estadoVal = estado == null ? "" : estado.trim();
        String desdeVal = (desde == null || desde.isBlank()) ? "1970-01-01" : desde.trim();
        String sql = "SELECT * FROM ventas "
                + "WHERE (:estado = '' OR estado = :estado) "
                + "AND creada_en >= :desde "
                + "ORDER BY creada_en DESC";
        return consultas.ejecutarParametrizada(sql, Venta.class, Map.of("estado", estadoVal, "desde", desdeVal));
    }

    public List<?> porFolio(String folio) {
        String patron = ConsultasInseguras.patronLike(folio);
        String sql = "SELECT * FROM ventas WHERE LOWER(folio) LIKE :patron";
        return consultas.ejecutarParametrizada(sql, Venta.class, Map.of("patron", patron));
    }
}
