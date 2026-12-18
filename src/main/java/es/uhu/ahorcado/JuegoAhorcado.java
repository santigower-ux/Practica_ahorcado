package es.uhu.ahorcado;

import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import es.uhu.ahorcado.config.AhorcadoProperties;
import es.uhu.ahorcado.consola.Consola;
import es.uhu.ahorcado.modelo.Competicion;
import es.uhu.ahorcado.modelo.EstadoPartida;
import es.uhu.ahorcado.modelo.Partida;
import es.uhu.ahorcado.modelo.ResultadoIntento;
import es.uhu.ahorcado.servicio.SelectorPalabras;
import es.uhu.ahorcado.servicio.ValidadorLibre;
import es.uhu.ahorcado.servicio.ValidadorPalabras;
import es.uhu.ahorcado.vista.DibujoAhorcado;

/**
 * Bucle del juego en consola: partida contra el sistema (v1.0) y entre dos jugadores (v1.1).
 */
@Component
@ConditionalOnProperty(prefix = "ahorcado", name = "consola-interactiva", havingValue = "true", matchIfMissing = true)
public class JuegoAhorcado implements CommandLineRunner {

    private final SelectorPalabras selector;
    private final DibujoAhorcado dibujo;
    private final Consola consola;
    private final int maxFallos;
    private final ValidadorPalabras validador;
    private final Random random;

    @Autowired
    public JuegoAhorcado(SelectorPalabras selector, DibujoAhorcado dibujo, Consola consola,
            AhorcadoProperties propiedades, ValidadorPalabras validador, Random random) {
        this.selector = selector;
        this.dibujo = dibujo;
        this.consola = consola;
        this.maxFallos = propiedades.maxFallos();
        this.validador = validador;
        this.random = random;
    }

    /** Constructor de v1.0, que usan las pruebas de regresion: sin diccionario. */
    public JuegoAhorcado(SelectorPalabras selector, DibujoAhorcado dibujo, Consola consola,
            AhorcadoProperties propiedades) {
        this(selector, dibujo, consola, propiedades, new ValidadorLibre(), new Random());
    }

    /** Menu inicial: partida contra el sistema (v1.0) o competicion de dos jugadores (v1.1). */
    @Override
    public void run(String... args) {
        consola.escribir("=== JUEGO DEL AHORCADO ===");
        consola.escribir("1. Un jugador contra el sistema");
        consola.escribir("2. Dos jugadores al mejor de cinco");
        while (true) {
            String opcion = consola.leerLinea("Elige una opcion (1 o 2): ");
            if (opcion == null) {
                consola.escribir("Fin de la entrada.");
                return;
            }
            switch (opcion.trim()) {
                case "1" -> {
                    jugar();
                    return;
                }
                case "2" -> {
                    jugarCompeticion();
                    return;
                }
                default -> consola.escribir("Opcion no valida.");
            }
        }
    }

    /** HU-05 y HU-06: dos jugadores al mejor de cinco; se sortea quien propone primero y los roles se alternan. */
    public Competicion jugarCompeticion() {
        consola.escribir("=== JUEGO DEL AHORCADO: DOS JUGADORES ===");
        consola.escribir("Gana el primero que llegue a " + Competicion.VICTORIAS_PARA_GANAR
                + " victorias (al mejor de cinco).");
        String jugador1 = pedirNombre("Nombre del jugador 1: ", null);
        String jugador2 = jugador1 == null ? null : pedirNombre("Nombre del jugador 2: ", jugador1);
        if (jugador2 == null) {
            consola.escribir("Fin de la entrada. Partida abandonada.");
            return null;
        }
        Competicion competicion = new Competicion(jugador1, jugador2, random);
        consola.escribir("Por sorteo, propone primero " + competicion.getProponente() + ".");

        int numeroPartida = 1;
        while (!competicion.haTerminado()) {
            consola.escribir("");
            consola.escribir("--- Partida " + numeroPartida + ": propone " + competicion.getProponente()
                    + ", adivina " + competicion.getAdivinador() + " ---");
            String palabra = pedirPalabra(competicion.getProponente());
            if (palabra == null) {
                consola.escribir("Fin de la entrada. Partida abandonada.");
                return competicion;
            }
            EstadoPartida estado = jugar(palabra);
            if (estado == EstadoPartida.EN_CURSO) {
                return competicion;
            }
            competicion.registrarResultado(estado);
            mostrarMarcador(competicion);
            numeroPartida++;
        }

        consola.escribir("");
        consola.escribir("Gana la competicion " + competicion.getGanador() + ".");
        return competicion;
    }

    /** v1.0: partida contra el sistema con una palabra elegida al azar (HU-01 a HU-04). */
    public EstadoPartida jugar() {
        return jugar(selector.seleccionar());
    }

    /** Partida con la palabra indicada. */
    public EstadoPartida jugar(String palabra) {
        Partida partida = new Partida(palabra, maxFallos);
        consola.escribir("Adivina la palabra. Tienes " + maxFallos + " fallos como maximo.");

        while (partida.getEstado() == EstadoPartida.EN_CURSO) {
            mostrarTablero(partida);
            String entrada = consola.leerLinea("Introduce una letra: ");
            if (entrada == null) {
                consola.escribir("Fin de la entrada. Partida abandonada.");
                return partida.getEstado();
            }
            entrada = entrada.trim();
            if (entrada.length() != 1 || !Character.isLetter(entrada.charAt(0))) {
                consola.escribir("Debes introducir una sola letra.");
                continue;
            }
            ResultadoIntento resultado = partida.intentar(entrada.charAt(0));
            switch (resultado) {
            case ACIERTO -> consola.escribir("Acierto.");
            case FALLO -> consola.escribir("Fallo.");
            case REPETIDA -> consola.escribir("Ya habias dicho esa letra. No cuenta como intento.");
            }
        }

        mostrarTablero(partida);
        if (partida.getEstado() == EstadoPartida.GANADA) {
            consola.escribir("Has ganado. La palabra era " + partida.getPalabra() + ".");
        } else {
            consola.escribir("Has perdido. La palabra era " + partida.getPalabra() + ".");
        }
        return partida.getEstado();
    }

    /** HU-05: pide la palabra sin mostrarla, hasta que tenga solo letras y el validador la acepte. */
    private String pedirPalabra(String proponente) {
        while (true) {
            String palabra = consola.leerOculto(proponente + ", escribe la palabra secreta (no se vera): ");
            if (palabra == null) {
                return null;
            }
            palabra = palabra.trim();
            if (palabra.isEmpty() || !palabra.chars().allMatch(Character::isLetter)) {
                consola.escribir("Solo se admiten letras.");
            } else if (!validador.esValida(palabra)) {
                consola.escribir("La palabra no esta en el diccionario (usa singular o infinitivo).");
            } else {
                return palabra;
            }
        }
    }

    private String pedirNombre(String mensaje, String otroJugador) {
        while (true) {
            String nombre = consola.leerLinea(mensaje);
            if (nombre == null) {
                return null;
            }
            nombre = nombre.trim();
            if (nombre.isEmpty()) {
                consola.escribir("El nombre no puede estar vacio.");
            } else if (nombre.equalsIgnoreCase(otroJugador)) {
                consola.escribir("Los dos jugadores deben tener nombres distintos.");
            } else {
                return nombre;
            }
        }
    }
    

    private void mostrarTablero(Partida partida) {
        consola.escribir("");
        consola.escribir(dibujo.dibujar(partida.getFallos()));
        consola.escribir("Palabra: " + partida.getPalabraOculta());
        String falladas = partida.getLetrasFalladas().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(" "));
        consola.escribir("Fallos (" + partida.getFallos() + "/" + maxFallos + "): " + falladas);
    }
    
    private void mostrarMarcador(Competicion competicion) {
        String jugador1 = competicion.getJugadores().get(0);
        String jugador2 = competicion.getJugadores().get(1);
        consola.escribir("Marcador: " + jugador1 + " " + competicion.getVictorias(jugador1)
                + " - " + competicion.getVictorias(jugador2) + " " + jugador2);
    }
}
