package es.uhu.ahorcado.servicio;

/**
 * Validador sin diccionario: se usa con ahorcado.validar-diccionario=false.
 * Que la palabra tenga solo letras lo comprueba JuegoAhorcado.
 */
public class ValidadorLibre implements ValidadorPalabras {

    @Override
    public boolean esValida(String palabra) {
        return true;
    }
}