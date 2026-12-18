package es.uhu.ahorcado.servicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Admite solo palabras que estan en src/main/resources/palabras.txt.
 * Ignora mayusculas y tildes, pero distingue la Ñ.
 */
public class ValidadorDiccionario implements ValidadorPalabras {

    private static final String RECURSO = "/palabras.txt";

    private final Set<String> palabras;

    public ValidadorDiccionario() {
        try (InputStream entrada = getClass().getResourceAsStream(RECURSO)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encuentra el diccionario " + RECURSO);
            }
            BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
            this.palabras = lector.lines()
                    .map(String::trim)
                    .filter(linea -> !linea.isEmpty())
                    .map(ValidadorDiccionario::normalizar)
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public boolean esValida(String palabra) {
        return palabra != null && palabras.contains(normalizar(palabra.trim()));
    }

    public int numeroPalabras() {
        return palabras.size();
    }

    static String normalizar(String palabra) {
        StringBuilder resultado = new StringBuilder();
        for (char c : palabra.toUpperCase(Locale.ROOT).toCharArray()) {
            if (c == 'Ñ') {
                resultado.append(c);
                continue;
            }
            String sinMarcas = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            resultado.append(sinMarcas.isEmpty() ? c : sinMarcas.charAt(0));
        }
        return resultado.toString();
    }
}
