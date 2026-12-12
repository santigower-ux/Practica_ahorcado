package es.uhu.ahorcado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import es.uhu.ahorcado.config.AhorcadoProperties;

@SpringBootTest(properties = "ahorcado.consola-interactiva=false")
class AhorcadoApplicationTests {

    @Autowired
    private ApplicationContext contexto;

    @Autowired
    private AhorcadoProperties propiedades;

    @Test
    void cargaLaConfiguracion() {
        assertEquals(6, propiedades.maxFallos());
        assertFalse(propiedades.palabras().isEmpty());
        assertEquals(0, contexto.getBeanNamesForType(JuegoAhorcado.class).length);
    }
}
