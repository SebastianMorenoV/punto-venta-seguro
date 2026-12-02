package com.curso.pv.config;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ConfiguracionConsultasInseguras {

    private final ConsultasInseguras consultas;

    public ConfiguracionConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> porCategoria(String categoria) {
        String sql = "SELECT * FROM configuracion WHERE categoria = :categoria ORDER BY clave";
        return consultas.ejecutarParametrizada(sql, Configuracion.class,
                Map.of("categoria", categoria == null ? "" : categoria.trim()));
    }
}
