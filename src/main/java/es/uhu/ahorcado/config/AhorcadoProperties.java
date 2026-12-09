package es.uhu.ahorcado.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Parametros del juego leidos de application.properties (prefijo "ahorcado").
 */
@ConfigurationProperties(prefix = "ahorcado")
public record AhorcadoProperties(List<String> palabras, @DefaultValue("6") int maxFallos) {

    public AhorcadoProperties {
        palabras = palabras == null ? List.of() : List.copyOf(palabras);
        if (maxFallos < 1) {
            throw new IllegalArgumentException("ahorcado.max-fallos debe ser mayor que 0");
        }
    }
}
