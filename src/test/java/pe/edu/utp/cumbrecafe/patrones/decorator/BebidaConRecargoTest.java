package pe.edu.utp.cumbrecafe.patrones.decorator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BebidaConRecargoTest {

    @Test
    void mantieneElPrecioBaseSinPersonalizacion() {
        Bebida bebida = new BebidaBase(new BigDecimal("9.50"));

        assertEquals(new BigDecimal("9.50"), bebida.precio());
    }

    @Test
    void sumaTamanoYLecheSinExtra() {
        Bebida base = new BebidaBase(new BigDecimal("9.50"));
        Bebida conTamano = new BebidaConRecargo(base, new BigDecimal("2.00"));
        Bebida conLeche = new BebidaConRecargo(conTamano, new BigDecimal("1.00"));

        assertEquals(new BigDecimal("12.50"), conLeche.precio());
    }

    @Test
    void acumulaLosRecargosDeTamanoLecheYExtra() {
        Bebida base = new BebidaBase(new BigDecimal("9.50"));
        Bebida conTamano = new BebidaConRecargo(base, new BigDecimal("2.00"));
        Bebida conLeche = new BebidaConRecargo(conTamano, new BigDecimal("1.00"));
        Bebida conExtra = new BebidaConRecargo(conLeche, new BigDecimal("2.50"));

        assertEquals(new BigDecimal("15.00"), conExtra.precio());
        assertEquals(new BigDecimal("9.50"), base.precio());
    }
}