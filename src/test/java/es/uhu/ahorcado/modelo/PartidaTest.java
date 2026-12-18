package es.uhu.ahorcado.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PartidaTest {

    @Test
    @DisplayName("HU-01: la palabra se muestra con un guion por posicion")
    void palabraInicialOculta() {
        Partida partida = new Partida("casa", 6);
        assertEquals("_ _ _ _", partida.getPalabraOculta());
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
    }

    @Test
    @DisplayName("HU-02: una letra acertada aparece en todas sus posiciones")
    void aciertoEnTodasLasPosiciones() {
        Partida partida = new Partida("CASA", 6);
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('a'));
        assertEquals("_ A _ A", partida.getPalabraOculta());
        assertEquals(0, partida.getFallos());
    }

    @Test
    @DisplayName("HU-02: una vocal con tilde cuenta como la vocal sin tilde")
    void vocalConTildeEsAcierto() {
        Partida partida = new Partida("SOL", 6);
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('ó'));
        assertEquals("_ O _", partida.getPalabraOculta());
        assertEquals(0, partida.getFallos());
    }

    @Test
    @DisplayName("HU-02: la Ñ es una letra distinta de la N")
    void enyeNoSeConfundeConEne() {
        Partida partida = new Partida("NIÑO", 6);
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('ñ'));
        assertEquals("_ _ Ñ _", partida.getPalabraOculta());
        assertEquals(ResultadoIntento.ACIERTO, partida.intentar('n'));
        assertEquals("N _ Ñ _", partida.getPalabraOculta());
    }

    @Test
    @DisplayName("HU-03: cada fallo se registra y reduce los intentos")
    void falloSeRegistra() {
        Partida partida = new Partida("CASA", 6);
        assertEquals(ResultadoIntento.FALLO, partida.intentar('x'));
        assertEquals(1, partida.getFallos());
        assertEquals(5, partida.getIntentosRestantes());
        assertEquals(List.of('X'), partida.getLetrasFalladas());
    }

    @Test
    @DisplayName("HU-04: se gana al descubrir todas las letras")
    void victoria() {
        Partida partida = new Partida("SOL", 6);
        partida.intentar('s');
        partida.intentar('o');
        partida.intentar('l');
        assertEquals(EstadoPartida.GANADA, partida.getEstado());
        assertEquals("S O L", partida.getPalabraOculta());
    }

    @Test
    @DisplayName("HU-04: se pierde al sexto fallo")
    void derrotaAlSextoFallo() {
        Partida partida = new Partida("SOL", 6);
        for (char c : "abcde".toCharArray()) {
            partida.intentar(c);
            assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
        }
        partida.intentar('f');
        assertEquals(EstadoPartida.PERDIDA, partida.getEstado());
        assertEquals(0, partida.getIntentosRestantes());
    }

    @Test
    void noSePuedeJugarTrasTerminar() {
        Partida partida = new Partida("A", 6);
        partida.intentar('a');
        assertThrows(IllegalStateException.class, () -> partida.intentar('b'));
    }

    @Test
    void rechazaCaracteresQueNoSonLetras() {
        Partida partida = new Partida("CASA", 6);
        assertThrows(IllegalArgumentException.class, () -> partida.intentar('3'));
        assertEquals(0, partida.getFallos());
    }

    @Test
    void rechazaPalabrasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> new Partida("", 6));
        assertThrows(IllegalArgumentException.class, () -> new Partida("ca sa", 6));
        assertThrows(IllegalArgumentException.class, () -> new Partida("CASA", 0));
    }
    @Test
    @DisplayName("HU-07: repetir una letra acertada no consume intento")
    void repetirAcertadaNoConsume() {
        Partida partida = new Partida("CASA", 6);
        partida.intentar('a');
        assertEquals(ResultadoIntento.REPETIDA, partida.intentar('a'));
        assertEquals("_ A _ A", partida.getPalabraOculta());
        assertEquals(0, partida.getFallos());
    }

    @Test
    @DisplayName("HU-07: repetir una letra fallada no suma otro fallo")
    void repetirFalladaNoSumaFallo() {
        Partida partida = new Partida("CASA", 6);
        partida.intentar('x');
        assertEquals(ResultadoIntento.REPETIDA, partida.intentar('x'));
        assertEquals(1, partida.getFallos());
        assertEquals(List.of('X'), partida.getLetrasFalladas());
    }

    @Test
    @DisplayName("HU-07: la vocal con tilde cuenta como la misma letra repetida")
    void vocalConTildeEsRepetida() {
        Partida partida = new Partida("SOL", 6);
        partida.intentar('o');
        assertEquals(ResultadoIntento.REPETIDA, partida.intentar('ó'));
        assertEquals(0, partida.getFallos());
    }

    @Test
    @DisplayName("HU-07: mayuscula y minuscula son la misma letra repetida")
    void mayusculaYMinusculaRepetida() {
        Partida partida = new Partida("CASA", 6);
        partida.intentar('X');
        assertEquals(ResultadoIntento.REPETIDA, partida.intentar('x'));
        assertEquals(1, partida.getFallos());
    }

    @Test
    @DisplayName("HU-07: repetir una letra con cinco fallos no provoca la derrota")
    void repetirNoProvocaDerrota() {
        Partida partida = new Partida("SOL", 6);
        for (char c : "abcde".toCharArray()) {
            partida.intentar(c);
        }
        assertEquals(ResultadoIntento.REPETIDA, partida.intentar('a'));
        assertEquals(5, partida.getFallos());
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
    }
}
