package es.uhu.ahorcado.consola;

/**
 * Abstraccion de la entrada y salida para poder probar el juego sin teclado.
 */
public interface Consola {

    /** Muestra el mensaje y devuelve la linea leida, o null si se acaba la entrada. */
    String leerLinea(String mensaje);

    void escribir(String texto);
    default String leerOculto(String mensaje) {
        return leerLinea(mensaje);
    }
}
