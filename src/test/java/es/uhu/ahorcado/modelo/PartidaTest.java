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
    @DisplayName("HU-02: una letra acertada aparece en todas sus posiciones")
    void aciertoEnTodasLasPosiciones() {
        Partida partida = new Partida("CASA");
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('a'));
        assertEquals("_ A _ A", partida.getPalabraOculta());
    }

    @Test
    @DisplayName("HU-02: se admiten minusculas y mayusculas")
    void ignoraMayusculas() {
        Partida partida = new Partida("casa");
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('C'));
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('s'));
        assertEquals("C _ S _", partida.getPalabraOculta());
    }

    @Test
    @DisplayName("HU-02: una letra que no esta no descubre nada")
    void letraAusente() {
        Partida partida = new Partida("CASA");
        assertEquals(ResultadoIntento.FALLO, partida.intentar('x'));
        assertEquals("_ _ _ _", partida.getPalabraOculta());
    }

    @Test
    void rechazaCaracteresQueNoSonLetras() {
        Partida partida = new Partida("CASA");
        assertThrows(IllegalArgumentException.class, () -> partida.intentar('3'));
    }

    @Test
    void rechazaPalabrasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(""));
        assertThrows(IllegalArgumentException.class, () -> new Partida("ca sa"));
    }
}
