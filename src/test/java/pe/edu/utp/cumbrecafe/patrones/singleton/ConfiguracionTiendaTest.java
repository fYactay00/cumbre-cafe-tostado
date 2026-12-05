package pe.edu.utp.cumbrecafe.patrones.singleton;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ConfiguracionTiendaTest {

    @Test
    void comparteLaMismaInstanciaDeConfiguracion() {
        ConfiguracionTienda primera = ConfiguracionTienda.getInstancia();
        ConfiguracionTienda segunda = ConfiguracionTienda.getInstancia();

        assertSame(primera, segunda);
        assertEquals("Cumbre Café Tostado", primera.getNombre());
        assertEquals("S/", primera.getSimboloMoneda());
    }
}