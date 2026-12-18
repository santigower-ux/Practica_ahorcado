package es.uhu.ahorcado.config;

import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import es.uhu.ahorcado.servicio.ValidadorDiccionario;
import es.uhu.ahorcado.servicio.ValidadorLibre;
import es.uhu.ahorcado.servicio.ValidadorPalabras;

@Configuration
public class AhorcadoConfig {

    @Bean
    public Random random() {
        return new Random();
    }

    /** HU-05: con ahorcado.validar-diccionario=false se admite cualquier palabra con solo letras. */
    @Bean
    public ValidadorPalabras validadorPalabras(
            @Value("${ahorcado.validar-diccionario:true}") boolean validarDiccionario) {
        if (validarDiccionario) {
            return new ValidadorDiccionario();
        }
        return new ValidadorLibre();
    }
}
