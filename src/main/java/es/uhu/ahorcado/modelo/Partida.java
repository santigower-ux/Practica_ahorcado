package es.uhu.ahorcado.modelo;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Estado y reglas de una partida del ahorcado contra el sistema.
 */
public class Partida {

    private final String palabra;
    private final int maxFallos;
    private final Set<Character> acertadas = new LinkedHashSet<>();
    private final List<Character> falladas = new ArrayList<>();

    public Partida(String palabra, int maxFallos) {
        if (palabra == null || palabra.isBlank() || !palabra.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("La palabra debe contener solo letras");
        }
        if (maxFallos < 1) {
            throw new IllegalArgumentException("El maximo de fallos debe ser mayor que 0");
        }
        StringBuilder normalizada = new StringBuilder();
        for (char c : palabra.toCharArray()) {
            normalizada.append(normalizar(c));
        }
        this.palabra = normalizada.toString();
        this.maxFallos = maxFallos;
    }

    /** Pasa la letra a mayuscula y le quita la tilde o la dieresis (o y o con tilde cuentan igual). La Ñ se conserva. */
    private static char normalizar(char letra) {
        char mayuscula = String.valueOf(letra).toUpperCase(Locale.ROOT).charAt(0);
        if (mayuscula == 'Ñ') {
            return mayuscula;
        }
        String sinMarcas = Normalizer.normalize(String.valueOf(mayuscula), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinMarcas.isEmpty() ? mayuscula : sinMarcas.charAt(0);
    }

    /**
     * HU-02 y HU-03: una letra acertada se descubre en todas sus posiciones; un fallo suma un error.
     * HU-07: repetir una letra ya dicha (acertada o fallada) no consume intento.
     */
    public ResultadoIntento intentar(char letra) {
        if (getEstado() != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida ya ha terminado");
        }
        if (!Character.isLetter(letra)) {
            throw new IllegalArgumentException("Solo se admiten letras");
        }
        char mayuscula = normalizar(letra);
        if (acertadas.contains(mayuscula) || falladas.contains(mayuscula)) {
            return ResultadoIntento.REPETIDA;
        }
        if (palabra.indexOf(mayuscula) >= 0) {
            acertadas.add(mayuscula);
            return ResultadoIntento.ACIERTO;
        }
        falladas.add(mayuscula);
        return ResultadoIntento.FALLO;
    }

    /** HU-01: la palabra se muestra con un guion por cada letra no descubierta. */
    public String getPalabraOculta() {
        StringBuilder sb = new StringBuilder();
        for (char c : palabra.toCharArray()) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(acertadas.contains(c) ? c : '_');
        }
        return sb.toString();
    }

    /** HU-04: victoria al descubrir todas las letras, derrota al llegar al maximo de fallos. */
    public EstadoPartida getEstado() {
        if (palabra.chars().allMatch(c -> acertadas.contains((char) c))) {
            return EstadoPartida.GANADA;
        }
        if (falladas.size() >= maxFallos) {
            return EstadoPartida.PERDIDA;
        }
        return EstadoPartida.EN_CURSO;
    }

    public int getFallos() {
        return falladas.size();
    }

    public int getIntentosRestantes() {
        return maxFallos - falladas.size();
    }

    public List<Character> getLetrasFalladas() {
        return List.copyOf(falladas);
    }

    public String getPalabra() {
        return palabra;
    }
}
