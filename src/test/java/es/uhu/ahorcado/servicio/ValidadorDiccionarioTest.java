package es.uhu.ahorcado.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorDiccionarioTest {

    private static ValidadorDiccionario validador;

    @BeforeAll
    static void cargarDiccionario() {
        validador = new ValidadorDiccionario();
    }

    @Test
    @DisplayName("HU-05: se carga el diccionario completo (85.838 palabras distintas sin tildes)")
    void cargaElDiccionario() {
        assertEquals(85838, validador.numeroPalabras());
    }

    @Test
    @DisplayName("HU-05: acepta palabras del diccionario sin importar mayusculas ni tildes")
    void aceptaPalabrasDelDiccionario() {
        assertTrue(validador.esValida("SOL"));
        assertTrue(validador.esValida("camión"));
        assertTrue(validador.esValida("CAMION"));
        assertTrue(validador.esValida("Año"));
    }

    @Test
    @DisplayName("HU-05: rechaza palabras inexistentes y plurales")
    void rechazaPalabrasQueNoEstan() {
        assertFalse(validador.esValida("SCDSERSFSD"));
        assertFalse(validador.esValida("PERROS"));
        assertFalse(validador.esValida(null));
    }

    @Test
    @DisplayName("HU-05: la Ñ no se confunde con la N")
    void enyeDistintaDeEne() {
        assertEquals("AÑO", ValidadorDiccionario.normalizar("año"));
        assertEquals("CAMION", ValidadorDiccionario.normalizar("camión"));
        assertNotEquals(ValidadorDiccionario.normalizar("ano"), ValidadorDiccionario.normalizar("año"));
    }

    @Test
    @DisplayName("HU-05: la dieresis se ignora y se quitan los espacios de los extremos")
    void dieresisYEspacios() {
        assertTrue(validador.esValida("PINGUINO"));
        assertTrue(validador.esValida("pingüino"));
        assertTrue(validador.esValida("  sol "));
    }
}