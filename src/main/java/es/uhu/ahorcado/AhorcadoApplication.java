package es.uhu.ahorcado;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AhorcadoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AhorcadoApplication.class, args);
    }
}
