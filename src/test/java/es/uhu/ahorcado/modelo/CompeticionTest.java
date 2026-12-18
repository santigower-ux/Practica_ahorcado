package es.uhu.ahorcado.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CompeticionTest {

    private Competicion nueva() {
        return new Competicion("Ana", "Luis", new Random(5));
    }

    @Test
    @DisplayName("HU-05: el primer proponente se sortea con el Random")
    void sorteoDelPrimerProponente() {
        int esperado = new Random(5).nextInt(2);
        Competicion competicion = nueva();
        assertEquals(List.of("Ana", "Luis").get(esperado), competicion.getProponente());
        assertEquals(List.of("Ana", "Luis").get(1 - esperado), competicion.getAdivinador());
    }

    @Test
    @DisplayName("HU-05: los roles se alternan tras cada partida")
    void rolesSeAlternan() {
        Competicion competicion = nueva();
        String proponente = competicion.getProponente();
        String adivinador = competicion.getAdivinador();
        competicion.registrarResultado(EstadoPartida.GANADA);
        assertEquals(adivinador, competicion.getProponente());
        assertEquals(proponente, competicion.getAdivinador());
    }

    @Test
    @DisplayName("HU-06: si el adivinador acierta, el punto es suyo")
    void puntoParaElAdivinador() {
        Competicion competicion = nueva();
        String adivinador = competicion.getAdivinador();
        competicion.registrarResultado(EstadoPartida.GANADA);
        assertEquals(1, competicion.getVictorias(adivinador));
        assertEquals(0, competicion.getVictorias(competicion.getAdivinador()));
    }

    @Test
    @DisplayName("HU-06: si el adivinador pierde, el punto es del proponente")
    void puntoParaElProponente() {
        Competicion competicion = nueva();
        String proponente = competicion.getProponente();
        competicion.registrarResultado(EstadoPartida.PERDIDA);
        assertEquals(1, competicion.getVictorias(proponente));
    }

    @Test
    @DisplayName("HU-06: gana el primero que llega a tres victorias (3-0)")
    void ganaAlLlegarATres() {
        Competicion competicion = nueva();
        String jugador = competicion.getAdivinador();
        competicion.registrarResultado(EstadoPartida.GANADA);   // jugador adivina y gana
        competicion.registrarResultado(EstadoPartida.PERDIDA);  // jugador propone y el rival falla
        assertFalse(competicion.haTerminado());
        competicion.registrarResultado(EstadoPartida.GANADA);   // jugador adivina y gana
        assertTrue(competicion.haTerminado());
        assertEquals(jugador, competicion.getGanador());
        assertEquals(3, competicion.getVictorias(jugador));
    }

    @Test
    @DisplayName("HU-06: al mejor de cinco termina como mucho en la quinta partida (3-2)")
    void terminaEnLaQuintaPartida() {
        Competicion competicion = nueva();
        String primerAdivinador = competicion.getAdivinador();
        int partidas = 0;
        while (!competicion.haTerminado()) {
            competicion.registrarResultado(EstadoPartida.GANADA);
            partidas++;
        }
        assertEquals(5, partidas);
        assertEquals(primerAdivinador, competicion.getGanador());
        assertEquals(3, competicion.getVictorias(primerAdivinador));
    }

    @Test
    void noSeRegistraTrasTerminarNiUnaPartidaEnCurso() {
        Competicion competicion = nueva();
        assertThrows(IllegalArgumentException.class, () -> competicion.registrarResultado(EstadoPartida.EN_CURSO));
        assertThrows(IllegalStateException.class, competicion::getGanador);
        while (!competicion.haTerminado()) {
            competicion.registrarResultado(EstadoPartida.GANADA);
        }
        assertThrows(IllegalStateException.class, () -> competicion.registrarResultado(EstadoPartida.GANADA));
    }

    @Test
    void rechazaNombresVaciosORepetidos() {
        Random random = new Random();
        assertThrows(IllegalArgumentException.class, () -> new Competicion(" ", "Luis", random));
        assertThrows(IllegalArgumentException.class, () -> new Competicion("Ana", null, random));
        assertThrows(IllegalArgumentException.class, () -> new Competicion("Ana", "ana", random));
        assertThrows(IllegalArgumentException.class, () -> nueva().getVictorias("Pepe"));
    }
}