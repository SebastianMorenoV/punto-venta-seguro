package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Consultas de usuarios endurecidas mediante parametros vinculados (mitigacion V-01 / CWE-89).
 */
@Repository
public class UsuarioConsultasInseguras {

    private final ConsultasInseguras consultas;

    public UsuarioConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public Usuario porUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String sql = "SELECT * FROM usuarios WHERE username = :username";
        List<?> resultado = consultas.ejecutarParametrizada(sql, Usuario.class, Map.of("username", username));
        return resultado.isEmpty() ? null : (Usuario) resultado.get(0);
    }

    public List<?> buscar(String texto) {
        String patron = ConsultasInseguras.patronLike(texto);
        String sql = "SELECT * FROM usuarios "
                + "WHERE LOWER(nombre) LIKE :patron "
                + "OR LOWER(username) LIKE :patron "
                + "ORDER BY nombre";
        return consultas.ejecutarParametrizada(sql, Usuario.class, Map.of("patron", patron));
    }

    public List<?> porRol(String rol) {
        String sql = "SELECT * FROM usuarios WHERE rol = :rol AND activo = true ORDER BY nombre";
        return consultas.ejecutarParametrizada(sql, Usuario.class, Map.of("rol", rol == null ? "" : rol));
    }
}
