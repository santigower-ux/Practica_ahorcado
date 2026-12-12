package es.uhu.ahorcado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uhu.ahorcado.config.AhorcadoProperties;
import es.uhu.ahorcado.consola.Consola;
import es.uhu.ahorcado.modelo.EstadoPartida;
import es.uhu.ahorcado.servicio.SelectorPalabras;
import es.uhu.ahorcado.vista.DibujoAhorcado;

class JuegoAhorcadoTest {

    /** Consola simulada: devuelve entradas preparadas y guarda la salida. */
    static class ConsolaFalsa implements Consola {
        private final Deque<String> entradas;
        private final List<String> salida = new ArrayList<>();

        ConsolaFalsa(String... entradas) {
            this.entradas = new ArrayDeque<>(List.of(entradas));
        }

        @Override
        public String leerLinea(String mensaje) {
            return entradas.poll();
        }

        @Override
        public void escribir(String texto) {
            salida.add(texto);
        }

        String texto() {
            return String.join("\n", salida);
        }
    }

    private JuegoAhorcado juegoCon(ConsolaFalsa consola) {
        AhorcadoProperties propiedades = new AhorcadoProperties(List.of("SOL"), 6);
        return new JuegoAhorcado(new SelectorPalabras(propiedades, new Random(1)), new DibujoAhorcado(),
                consola, propiedades);
    }

    @Test
    @DisplayName("HU-04: partida completa con victoria")
    void partidaGanada() {
        ConsolaFalsa consola = new ConsolaFalsa("s", "x", "o", "l");
        assertEquals(EstadoPartida.GANADA, juegoCon(consola).jugar());
        assertTrue(consola.texto().contains("Palabra: _ _ _"));
        assertTrue(consola.texto().contains("Has ganado. La palabra era SOL."));
    }

    @Test
    @DisplayName("HU-04: partida completa con derrota tras seis fallos")
    void partidaPerdida() {
        ConsolaFalsa consola = new ConsolaFalsa("a", "b", "c", "d", "e", "f");
        assertEquals(EstadoPartida.PERDIDA, juegoCon(consola).jugar());
        assertTrue(consola.texto().contains("Fallos (6/6): A B C D E F"));
        assertTrue(consola.texto().contains("Has perdido. La palabra era SOL."));
    }

    @Test
    void entradaInvalidaNoCuentaComoFallo() {
        ConsolaFalsa consola = new ConsolaFalsa("", "12", "ab", "s", "o", "l");
        assertEquals(EstadoPartida.GANADA, juegoCon(consola).jugar());
        assertTrue(consola.texto().contains("Debes introducir una sola letra."));
        assertTrue(consola.texto().contains("Fallos (0/6)"));
    }

    @Test
    void finDeEntradaAbandonaLaPartida() {
        ConsolaFalsa consola = new ConsolaFalsa("s");
        assertEquals(EstadoPartida.EN_CURSO, juegoCon(consola).jugar());
        assertTrue(consola.texto().contains("Partida abandonada"));
    }
}
