package es.uhu.ahorcado.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DibujoAhorcadoTest {

    private final DibujoAhorcado dibujo = new DibujoAhorcado();

    @Test
    @DisplayName("HU-03: hay una etapa distinta para 0 a 6 fallos")
    void sieteEtapasDistintas() {
        assertEquals(7, dibujo.numeroEtapas());
        Set<String> etapas = new HashSet<>();
        for (int i = 0; i <= 6; i++) {
            etapas.add(dibujo.dibujar(i));
        }
        assertEquals(7, etapas.size());
    }

    @Test
    void elDibujoAvanzaConCadaFallo() {
        for (int i = 1; i <= 6; i++) {
            assertNotEquals(dibujo.dibujar(i - 1), dibujo.dibujar(i));
        }
    }

    @Test
    void valoresFueraDeRangoSeAcotan() {
        assertEquals(dibujo.dibujar(0), dibujo.dibujar(-1));
        assertEquals(dibujo.dibujar(6), dibujo.dibujar(9));
    }
}
