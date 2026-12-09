package es.uhu.ahorcado.servicio;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uhu.ahorcado.config.AhorcadoProperties;

class SelectorPalabrasTest {

    @Test
    @DisplayName("HU-01: la palabra se elige del conjunto predefinido y en mayusculas")
    void eligeDelConjunto() {
        List<String> palabras = List.of("casa", "perro", "gato");
        SelectorPalabras selector = new SelectorPalabras(new AhorcadoProperties(palabras, 6), new Random(42));
        for (int i = 0; i < 20; i++) {
            String elegida = selector.seleccionar();
            assertTrue(List.of("CASA", "PERRO", "GATO").contains(elegida), elegida);
        }
    }

    @Test
    void sinPalabrasLanzaExcepcion() {
        SelectorPalabras selector = new SelectorPalabras(new AhorcadoProperties(List.of(" "), 6), new Random());
        assertThrows(IllegalStateException.class, selector::seleccionar);
    }
}
