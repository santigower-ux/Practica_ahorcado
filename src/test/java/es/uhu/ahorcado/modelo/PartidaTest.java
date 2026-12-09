package es.uhu.ahorcado.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PartidaTest {

    @Test
    @DisplayName("HU-01: la palabra se muestra con un guion por posicion")
    void palabraInicialOculta() {
        Partida partida = new Partida("casa");
        assertEquals("_ _ _ _", partida.getPalabraOculta());
        assertEquals("CASA", partida.getPalabra());
    }

    @Test
    void rechazaPalabrasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(""));
        assertThrows(IllegalArgumentException.class, () -> new Partida("ca sa"));
    }
}
