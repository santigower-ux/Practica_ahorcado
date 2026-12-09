package es.uhu.ahorcado.modelo;

import java.util.Locale;

/**
 * Estado y reglas de una partida del ahorcado contra el sistema.
 */
public class Partida {

    private final String palabra;

    public Partida(String palabra) {
        if (palabra == null || palabra.isBlank() || !palabra.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("La palabra debe contener solo letras");
        }
        this.palabra = palabra.toUpperCase(Locale.ROOT);
    }

    /** HU-01: la palabra se muestra con un guion por cada letra no descubierta. */
    public String getPalabraOculta() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabra.length(); i++) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append('_');
        }
        return sb.toString();
    }

    public String getPalabra() {
        return palabra;
    }
}
