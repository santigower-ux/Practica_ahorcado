package es.uhu.ahorcado;

import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import es.uhu.ahorcado.config.AhorcadoProperties;
import es.uhu.ahorcado.consola.Consola;
import es.uhu.ahorcado.modelo.EstadoPartida;
import es.uhu.ahorcado.modelo.Partida;
import es.uhu.ahorcado.modelo.ResultadoIntento;
import es.uhu.ahorcado.servicio.SelectorPalabras;
import es.uhu.ahorcado.vista.DibujoAhorcado;

/**
 * Bucle de una partida en consola contra el sistema (v1.0).
 */
@Component
@ConditionalOnProperty(prefix = "ahorcado", name = "consola-interactiva", havingValue = "true", matchIfMissing = true)
public class JuegoAhorcado implements CommandLineRunner {

    private final SelectorPalabras selector;
    private final DibujoAhorcado dibujo;
    private final Consola consola;
    private final int maxFallos;

    public JuegoAhorcado(SelectorPalabras selector, DibujoAhorcado dibujo, Consola consola,
            AhorcadoProperties propiedades) {
        this.selector = selector;
        this.dibujo = dibujo;
        this.consola = consola;
        this.maxFallos = propiedades.maxFallos();
    }

    @Override
    public void run(String... args) {
        jugar();
    }

    public EstadoPartida jugar() {
        Partida partida = new Partida(selector.seleccionar(), maxFallos);
        consola.escribir("=== JUEGO DEL AHORCADO ===");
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
            consola.escribir(resultado == ResultadoIntento.ACIERTO ? "Acierto." : "Fallo.");
        }

        mostrarTablero(partida);
        if (partida.getEstado() == EstadoPartida.GANADA) {
            consola.escribir("Has ganado. La palabra era " + partida.getPalabra() + ".");
        } else {
            consola.escribir("Has perdido. La palabra era " + partida.getPalabra() + ".");
        }
        return partida.getEstado();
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
}
