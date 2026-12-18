package es.uhu.ahorcado.consola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;

import org.springframework.stereotype.Component;

@Component
public class ConsolaEstandar implements Consola {

    private final BufferedReader lector;

    public ConsolaEstandar() {
        String codificacion = System.getProperty("stdin.encoding", Charset.defaultCharset().name());
        this.lector = new BufferedReader(new InputStreamReader(System.in, Charset.forName(codificacion)));
    }

    @Override
    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        System.out.flush();
        try {
            return lector.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void escribir(String texto) {
        System.out.println(texto);
    }
    @Override
    public String leerOculto(String mensaje) {
        java.io.Console terminal = System.console();
        if (terminal != null) {
            char[] leido = terminal.readPassword("%s", mensaje);
            return leido == null ? null : new String(leido);
        }
        String linea = leerLinea(mensaje);
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
        return linea;
    }
}
