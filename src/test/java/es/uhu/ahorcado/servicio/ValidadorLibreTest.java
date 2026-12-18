package es.uhu.ahorcado.servicio;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorLibreTest {

    @Test
    @DisplayName("HU-05: sin diccionario se admite cualquier palabra")
    void aceptaCualquierPalabra() {
        ValidadorLibre validador = new ValidadorLibre();
        assertTrue(validador.esValida("SCDSERSFSD"));
        assertTrue(validador.esValida("PERROS"));
    }
}