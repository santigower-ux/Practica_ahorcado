package es.uhu.ahorcado.modelo;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Estado y reglas de una partida del ahorcado contra el sistema.
 */
public class Partida {

    private final String palabra;
    private final Set<Character> acertadas = new LinkedHashSet<>();

    public Partida(String palabra) {
        if (palabra == null || palabra.isBlank() || !palabra.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("La palabra debe contener solo letras");
        }
        this.palabra = palabra.toUpperCase(Locale.ROOT);
    }

    /** HU-02: una letra acertada se descubre en todas sus posiciones. */
    public ResultadoIntento intentar(char letra) {
        if (!Character.isLetter(letra)) {
            throw new IllegalArgumentException("Solo se admiten letras");
        }
        char mayuscula = Character.toUpperCase(letra);
        if (palabra.indexOf(mayuscula) >= 0) {
            acertadas.add(mayuscula);
            return ResultadoIntento.ACIERTO;
        }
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

    public String getPalabra() {
        return palabra;
    }
}
