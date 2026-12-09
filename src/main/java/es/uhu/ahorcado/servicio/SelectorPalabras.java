package es.uhu.ahorcado.servicio;

import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.springframework.stereotype.Service;

import es.uhu.ahorcado.config.AhorcadoProperties;

/**
 * Elige al azar la palabra secreta de entre el conjunto predefinido (HU-01).
 */
@Service
public class SelectorPalabras {

    private final List<String> palabras;
    private final Random random;

    public SelectorPalabras(AhorcadoProperties propiedades, Random random) {
        this.palabras = propiedades.palabras().stream()
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .map(p -> p.toUpperCase(Locale.ROOT))
                .toList();
        this.random = random;
    }

    public String seleccionar() {
        if (palabras.isEmpty()) {
            throw new IllegalStateException("No hay palabras configuradas en ahorcado.palabras");
        }
        return palabras.get(random.nextInt(palabras.size()));
    }
}
