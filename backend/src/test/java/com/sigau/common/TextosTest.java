package com.sigau.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TextosTest {

    @Test
    void devuelveNuloSiElTextoEsNuloOVacio() {
        assertNull(Textos.limpiar(null));
        assertNull(Textos.limpiar("   "));
    }

    @Test
    void quitaEspaciosSobrantes() {
        assertEquals("Av. Rivadavia 1200", Textos.limpiar("  Av.   Rivadavia  1200 "));
    }

    @Test
    void escribeLasCallesSiempreIgual() {
        assertEquals("Av. Rivadavia", Textos.nombreDeCalle("av. rivadavia"));
        assertEquals("Av. Rivadavia", Textos.nombreDeCalle("AVENIDA  RIVADAVIA"));
        assertEquals("Av. Rivadavia", Textos.nombreDeCalle("Av.Rivadavia"));
        assertEquals("Gral. José de San Martín", Textos.nombreDeCalle("gral josé DE san martín"));
        assertEquals("Pío XII", Textos.nombreDeCalle("pío xii"));
    }

    @Test
    void comparaSinTildesNiMayusculas() {
        assertEquals(Textos.clave("Núñez"), Textos.clave("nunez"));
    }
}
