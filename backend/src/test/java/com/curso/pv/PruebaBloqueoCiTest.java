package com.curso.pv;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Prueba intencionalmente fallida para evidenciar el bloqueo de merge en GitHub
 * cuando el status check obligatorio "Backend Build & Test" no pasa (Bloque B).
 * Este PR NO debe mergearse a main.
 */
class PruebaBloqueoCiTest {

    @Test
    void pruebaIntencionalParaBloquearMerge() {
        fail("Fallo intencional para demostrar que el Ruleset bloquea el merge cuando CI falla.");
    }
}
