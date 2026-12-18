package es.uhu.ahorcado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import es.uhu.ahorcado.modelo.Competicion;
import es.uhu.ahorcado.modelo.EstadoPartida;
import es.uhu.ahorcado.servicio.SelectorPalabras;
import es.uhu.ahorcado.servicio.ValidadorDiccionario;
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

    /** v1.1: juego con el diccionario real y sorteo reproducible. */
    private JuegoAhorcado juegoConDiccionario(ConsolaFalsa consola) {
        AhorcadoProperties propiedades = new AhorcadoProperties(List.of("SOL"), 6);
        return new JuegoAhorcado(new SelectorPalabras(propiedades, new Random(1)), new DibujoAhorcado(),
                consola, propiedades, new ValidadorDiccionario(), new Random(5));
    }

    @Test
    @DisplayName("HU-06: competicion completa al mejor de cinco hasta que uno llega a tres")
    void competicionCompleta() {
        List<String> entradas = new ArrayList<>(List.of("Ana", "Luis"));
        for (int i = 0; i < 5; i++) {
            entradas.addAll(List.of("SOL", "s", "o", "l"));
        }
        ConsolaFalsa consola = new ConsolaFalsa(entradas.toArray(String[]::new));
        Competicion competicion = juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(competicion.haTerminado());
        assertEquals(3, competicion.getVictorias(competicion.getGanador()));
        assertTrue(consola.texto().contains("--- Partida 5:"));
        assertTrue(consola.texto().contains("Gana la competicion " + competicion.getGanador() + "."));
    }

    @Test
    @DisplayName("HU-05: la palabra propuesta no aparece en la salida antes de terminar la partida")
    void palabraPropuestaOculta() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).jugarCompeticion();
        String texto = consola.texto();
        String antesDelFinal = texto.substring(0, texto.indexOf("Has ganado"));
        assertFalse(antesDelFinal.contains("SOL"));
        assertTrue(texto.contains("Marcador:"));
    }

    @Test
    @DisplayName("HU-05: se vuelve a pedir la palabra si no tiene solo letras o no esta en el diccionario")
    void palabraInvalidaSeVuelveAPedir() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "ca sa", "R2D2", "SCDSERSFSD", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(consola.texto().contains("Solo se admiten letras."));
        assertTrue(consola.texto().contains("La palabra no esta en el diccionario"));
        assertTrue(consola.texto().contains("Has ganado. La palabra era SOL."));
    }

    @Test
    @DisplayName("HU-05: los nombres no pueden estar vacios ni repetirse")
    void nombresVaciosORepetidos() {
        ConsolaFalsa consola = new ConsolaFalsa("", "Ana", "ana", "Luis");
        Competicion competicion = juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(consola.texto().contains("El nombre no puede estar vacio."));
        assertTrue(consola.texto().contains("Los dos jugadores deben tener nombres distintos."));
        assertEquals(List.of("Ana", "Luis"), competicion.getJugadores());
    }

    @Test
    @DisplayName("HU-07: una letra repetida avisa y no cuenta como fallo")
    void letraRepetidaAvisa() {
        ConsolaFalsa consola = new ConsolaFalsa("x", "x", "s", "o", "l");
        assertEquals(EstadoPartida.GANADA, juegoCon(consola).jugar("SOL"));
        assertTrue(consola.texto().contains("Ya habias dicho esa letra. No cuenta como intento."));
        assertTrue(consola.texto().contains("Fallos (1/6): X"));
    }

    private static final List<String> JUGADORES = List.of("Ana", "Luis");
    /** Con new Random(5), el mismo sorteo que hace juegoConDiccionario. */
    private static final String PRIMER_PROPONENTE = JUGADORES.get(new Random(5).nextInt(2));
    private static final String PRIMER_ADIVINADOR = JUGADORES.get(1 - new Random(5).nextInt(2));

    @Test
    @DisplayName("HU-05: los roles se alternan entre la primera y la segunda partida")
    void rolesSeAlternanEnLaSalida() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "SOL", "s", "o", "l", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(consola.texto().contains(
                "--- Partida 1: propone " + PRIMER_PROPONENTE + ", adivina " + PRIMER_ADIVINADOR + " ---"));
        assertTrue(consola.texto().contains(
                "--- Partida 2: propone " + PRIMER_ADIVINADOR + ", adivina " + PRIMER_PROPONENTE + " ---"));
    }

    @Test
    @DisplayName("HU-06: el marcador muestra las victorias de cada jugador")
    void marcadorTrasLaPrimeraPartida() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).jugarCompeticion();
        String esperado = PRIMER_ADIVINADOR.equals("Ana") ? "Marcador: Ana 1 - 0 Luis" : "Marcador: Ana 0 - 1 Luis";
        assertTrue(consola.texto().contains(esperado));
    }

    @Test
    @DisplayName("HU-05: se admite una palabra de una sola letra si esta en el diccionario")
    void palabraDeUnaLetra() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "A", "a");
        juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(consola.texto().contains("Has ganado. La palabra era A."));
    }

    @Test
    @DisplayName("HU-05: una palabra vacia se vuelve a pedir")
    void palabraVaciaSeVuelveAPedir() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).jugarCompeticion();
        assertTrue(consola.texto().contains("Solo se admiten letras."));
        assertTrue(consola.texto().contains("Has ganado. La palabra era SOL."));
    }

    @Test
    @DisplayName("HU-06: si se acaba la entrada a mitad, la competicion queda sin terminar")
    void abandonoAMitadDeCompeticion() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana", "Luis", "SOL", "s");
        Competicion competicion = juegoConDiccionario(consola).jugarCompeticion();
        assertFalse(competicion.haTerminado());
        assertTrue(consola.texto().contains("Partida abandonada"));
        assertFalse(consola.texto().contains("Gana la competicion"));
    }

    @Test
    void finDeEntradaAlPedirNombres() {
        ConsolaFalsa consola = new ConsolaFalsa("Ana");
        assertEquals(null, juegoConDiccionario(consola).jugarCompeticion());
        assertTrue(consola.texto().contains("Partida abandonada"));
    }
    @Test
    @DisplayName("HU-08: desde el menu se puede jugar contra el sistema, como en v1.0")
    void menuContraElSistema() {
        ConsolaFalsa consola = new ConsolaFalsa("1", "s", "o", "l");
        juegoConDiccionario(consola).run();
        assertTrue(consola.texto().contains("Has ganado. La palabra era SOL."));
        assertFalse(consola.texto().contains("DOS JUGADORES"));
    }

    @Test
    @DisplayName("HU-06: desde el menu se puede jugar la competicion de dos jugadores")
    void menuDosJugadores() {
        ConsolaFalsa consola = new ConsolaFalsa("2", "Ana", "Luis", "SOL", "s", "o", "l");
        juegoConDiccionario(consola).run();
        assertTrue(consola.texto().contains("DOS JUGADORES"));
        assertTrue(consola.texto().contains("Marcador:"));
    }

    @Test
    void menuOpcionNoValidaSeVuelveAPedir() {
        ConsolaFalsa consola = new ConsolaFalsa("3", "", "1", "s", "o", "l");
        juegoConDiccionario(consola).run();
        assertTrue(consola.texto().contains("Opcion no valida."));
        assertTrue(consola.texto().contains("Has ganado. La palabra era SOL."));
    }
}
