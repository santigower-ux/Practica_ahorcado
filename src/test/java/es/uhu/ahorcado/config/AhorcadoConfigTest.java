package es.uhu.ahorcado.config;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uhu.ahorcado.servicio.ValidadorDiccionario;
import es.uhu.ahorcado.servicio.ValidadorLibre;

class AhorcadoConfigTest {

    private final AhorcadoConfig configuracion = new AhorcadoConfig();

    @Test
    @DisplayName("HU-05: con validar-diccionario=true se valida con el diccionario")
    void conDiccionario() {
        assertInstanceOf(ValidadorDiccionario.class, configuracion.validadorPalabras(true));
    }

    @Test
    @DisplayName("HU-05: con validar-diccionario=false se usa el validador libre")
    void sinDiccionario() {
        assertInstanceOf(ValidadorLibre.class, configuracion.validadorPalabras(false));
    }
}