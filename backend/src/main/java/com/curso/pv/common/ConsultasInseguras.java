package com.curso.pv.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Utilidad segura para ejecutar consultas nativas parametrizadas (mitigacion V-01 / CWE-89).
 * Todas las entradas del usuario se vinculan mediante parametros nombrados (:param),
 * evitando concatenacion de cadenas SQL.
 */
@Repository
public class ConsultasInseguras {

    @PersistenceContext
    private EntityManager em;

    public List<?> ejecutarParametrizada(String sqlConstante, Class<?> entidad, Map<String, Object> parametros) {
        Query query = em.createNativeQuery(sqlConstante, entidad);
        if (parametros != null) {
            for (Map.Entry<String, Object> entrada : parametros.entrySet()) {
                query.setParameter(entrada.getKey(), entrada.getValue());
            }
        }
        return query.getResultList();
    }

    public EntityManager gestor() {
        return em;
    }

    public static String patronLike(String valor) {
        String limpio = valor == null ? "" : valor.trim().toLowerCase();
        return "%" + limpio + "%";
    }
}
