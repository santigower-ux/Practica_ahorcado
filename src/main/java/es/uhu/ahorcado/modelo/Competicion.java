package es.uhu.ahorcado.modelo;

import java.util.Random;

/**
 * Dos jugadores que se turnan para proponer y adivinar la palabra (HU-05).
 */
public class Competicion {

    private final String[] jugadores;
    private int proponente;

    public Competicion(String jugador1, String jugador2, Random random) {
        if (jugador1 == null || jugador1.isBlank() || jugador2 == null || jugador2.isBlank()) {
            throw new IllegalArgumentException("Los jugadores deben tener nombre");
        }
        if (jugador1.trim().equalsIgnoreCase(jugador2.trim())) {
            throw new IllegalArgumentException("Los jugadores deben tener nombres distintos");
        }
        this.jugadores = new String[] { jugador1.trim(), jugador2.trim() };
        this.proponente = random.nextInt(2);
    }

    public String getProponente() {
        return jugadores[proponente];
    }

    public String getAdivinador() {
        return jugadores[1 - proponente];
    }

    /** Intercambia los roles para la siguiente partida. */
    public void cambiarRoles() {
        proponente = 1 - proponente;
    }
}