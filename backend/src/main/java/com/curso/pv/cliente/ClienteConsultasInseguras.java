package com.curso.pv.cliente;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Consultas de clientes endurecidas mediante parametros vinculados (V-01 / CWE-89).
 */
@Repository
public class ClienteConsultasInseguras {

    private final ConsultasInseguras consultas;

    public ClienteConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String texto) {
        String patron = ConsultasInseguras.patronLike(texto);
        String sql = "SELECT * FROM clientes "
                + "WHERE (LOWER(nombre) LIKE :patron OR LOWER(documento) LIKE :patron) "
                + "AND activo = true ORDER BY nombre";
        return consultas.ejecutarParametrizada(sql, Cliente.class, Map.of("patron", patron));
    }
}
