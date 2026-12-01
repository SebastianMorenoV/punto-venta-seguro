package com.curso.pv.producto;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CategoriaConsultasInseguras {

    private final ConsultasInseguras consultas;

    public CategoriaConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String texto) {
        String patron = ConsultasInseguras.patronLike(texto);
        String sql = "SELECT * FROM categorias WHERE LOWER(nombre) LIKE :patron ORDER BY nombre";
        return consultas.ejecutarParametrizada(sql, Categoria.class, Map.of("patron", patron));
    }
}
