package com.curso.pv.pago;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Consultas de pagos endurecidas mediante parametros vinculados (V-01 / CWE-89).
 */
@Repository
public class PagoConsultasInseguras {

    private final ConsultasInseguras consultas;

    public PagoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> porTarjeta(String numero) {
        String sql = "SELECT * FROM pagos WHERE numero_tarjeta = :numero";
        return consultas.ejecutarParametrizada(sql, Pago.class,
                Map.of("numero", numero == null ? "" : numero.trim()));
    }
}
