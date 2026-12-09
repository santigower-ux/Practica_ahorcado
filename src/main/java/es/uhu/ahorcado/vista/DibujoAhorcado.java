package es.uhu.ahorcado.vista;

import org.springframework.stereotype.Component;

/**
 * Representacion progresiva del ahorcado: una etapa por cada fallo, de 0 a 6 (HU-03).
 */
@Component
public class DibujoAhorcado {

    private static final String[] ETAPAS = {
        """
          +---+
          |   |
              |
              |
              |
        =========""",
        """
          +---+
          |   |
          O   |
              |
              |
        =========""",
        """
          +---+
          |   |
          O   |
          |   |
              |
        =========""",
        """
          +---+
          |   |
          O   |
         /|   |
              |
        =========""",
        """
          +---+
          |   |
          O   |
         /|\\  |
              |
        =========""",
        """
          +---+
          |   |
          O   |
         /|\\  |
         /    |
        =========""",
        """
          +---+
          |   |
          O   |
         /|\\  |
         / \\  |
        ========="""
    };

    public String dibujar(int fallos) {
        int etapa = Math.max(0, Math.min(fallos, ETAPAS.length - 1));
        return ETAPAS[etapa];
    }

    public int numeroEtapas() {
        return ETAPAS.length;
    }
}
