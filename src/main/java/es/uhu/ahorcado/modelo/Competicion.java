package es.uhu.ahorcado.modelo;

import java.util.List;
import java.util.Random;

/**
 * Dos jugadores que se turnan para proponer y adivinar la palabra (HU-05)
 * y acumulan victorias al mejor de cinco: gana el primero que llega a tres (HU-06).
 */
public class Competicion {

    public static final int VICTORIAS_PARA_GANAR = 3;

    private final String[] jugadores;
    private final int[] victorias = new int[2];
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

    public List<String> getJugadores() {
        return List.of(jugadores);
    }

    /** Intercambia los roles para la siguiente partida. */
    public void cambiarRoles() {
        proponente = 1 - proponente;
    }

    /** HU-06: si el adivinador gana suma el, si pierde suma el proponente; despues se alternan los roles. */
    public void registrarResultado(EstadoPartida estado) {
        if (haTerminado()) {
            throw new IllegalStateException("La competicion ya ha terminado");
        }
        if (estado == null || estado == EstadoPartida.EN_CURSO) {
            throw new IllegalArgumentException("Solo se registran partidas terminadas");
        }
        int ganador = estado == EstadoPartida.GANADA ? 1 - proponente : proponente;
        victorias[ganador]++;
        cambiarRoles();
    }

    public int getVictorias(String jugador) {
        for (int i = 0; i < jugadores.length; i++) {
            if (jugadores[i].equals(jugador)) {
                return victorias[i];
            }
        }
        throw new IllegalArgumentException("Jugador desconocido: " + jugador);
    }

    public boolean haTerminado() {
        return victorias[0] >= VICTORIAS_PARA_GANAR || victorias[1] >= VICTORIAS_PARA_GANAR;
    }

    public String getGanador() {
        if (!haTerminado()) {
            throw new IllegalStateException("La competicion no ha terminado");
        }
        return victorias[0] >= VICTORIAS_PARA_GANAR ? jugadores[0] : jugadores[1];
    }
}