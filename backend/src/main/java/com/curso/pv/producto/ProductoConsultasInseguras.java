package com.curso.pv.producto;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Consultas de productos endurecidas mediante parametros vinculados y validacion numerica (V-01 / CWE-89).
 */
@Repository
public class ProductoConsultasInseguras {

    private final ConsultasInseguras consultas;

    public ProductoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String texto) {
        String patron = ConsultasInseguras.patronLike(texto);
        String sql = "SELECT * FROM productos "
                + "WHERE (LOWER(nombre) LIKE :patron OR LOWER(sku) LIKE :patron) "
                + "AND activo = true ORDER BY nombre";
        return consultas.ejecutarParametrizada(sql, Producto.class, Map.of("patron", patron));
    }

    public List<?> buscarPorRango(String minimo, String maximo) {
        BigDecimal min = new BigDecimal(minimo.trim());
        BigDecimal max = new BigDecimal(maximo.trim());
        String sql = "SELECT * FROM productos "
                + "WHERE precio >= :minimo "
                + "AND precio <= :maximo "
                + "AND activo = true ORDER BY precio DESC";
        return consultas.ejecutarParametrizada(sql, Producto.class, Map.of("minimo", min, "maximo", max));
    }

    public Producto porSku(String sku) {
        if (sku == null || sku.isBlank()) {
            return null;
        }
        String sql = "SELECT * FROM productos WHERE LOWER(sku) = :sku";
        List<?> resultado = consultas.ejecutarParametrizada(sql, Producto.class, Map.of("sku", sku.trim().toLowerCase()));
        return resultado.isEmpty() ? null : (Producto) resultado.get(0);
    }
}
