package pe.edu.utp.cumbrecafe.patrones.factorymethod;

import org.junit.jupiter.api.Test;

import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CreadorPagoTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 5, 10, 0);
    private final Pedido pedido = new Pedido(fecha);

    @Test
    void registraUnPagoEnEfectivo() {
        comprobarPago(new CreadorPagoEfectivo(), MetodoPago.EFECTIVO);
    }

    @Test
    void registraUnPagoConTarjeta() {
        comprobarPago(new CreadorPagoTarjeta(), MetodoPago.TARJETA);
    }

    private void comprobarPago(CreadorPago creador, MetodoPago metodoEsperado) {
        var pago = creador.registrar(pedido, fecha);

        assertEquals(metodoEsperado, creador.metodo());
        assertEquals(metodoEsperado, pago.getMetodo());
        assertSame(pedido, pago.getPedido());
        assertEquals(fecha, pago.getRegistradoEn());
    }
}