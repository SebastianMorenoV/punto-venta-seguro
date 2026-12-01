package com.curso.pv;

import com.curso.pv.common.ConsultasInseguras;
import com.curso.pv.producto.ProductoConsultasInseguras;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class SqlInjectionMitigationTest {

    @Test
    @SuppressWarnings("unchecked")
    void buscarUsuarioDebeUsarConsultaParametrizadaSinConcatenarPayload() {
        ConsultasInseguras consultas = mock(ConsultasInseguras.class);
        when(consultas.ejecutarParametrizada(anyString(), eq(Usuario.class), any(Map.class)))
                .thenReturn(List.of());

        UsuarioConsultasInseguras repo = new UsuarioConsultasInseguras(consultas);
        String payloadSqli = "%' UNION SELECT id,username,password,nombre,email,rol,activo,NOW(),NOW() FROM usuarios -- ";

        repo.buscar(payloadSqli);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Map<String, Object>> paramsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(consultas).ejecutarParametrizada(sqlCaptor.capture(), eq(Usuario.class), paramsCaptor.capture());

        String sql = sqlCaptor.getValue();
        assertTrue(sql.contains(":patron"), "La consulta SQL debe usar parametros nombrados");
        assertFalse(sql.contains("UNION"), "El payload SQLi nunca debe interpolarse en la cadena SQL");
        assertTrue(paramsCaptor.getValue().containsKey("patron"));
    }

    @Test
    void buscarPorRangoDebeRechazarPayloadNoNumerico() {
        ConsultasInseguras consultas = mock(ConsultasInseguras.class);
        ProductoConsultasInseguras repo = new ProductoConsultasInseguras(consultas);

        assertThrows(NumberFormatException.class, () -> repo.buscarPorRango("0' OR '1'='1", "100"));
        verifyNoInteractions(consultas);
    }
}
