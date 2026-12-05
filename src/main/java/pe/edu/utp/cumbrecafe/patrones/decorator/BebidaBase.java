package pe.edu.utp.cumbrecafe.patrones.decorator;

import java.math.BigDecimal;

public class BebidaBase implements Bebida {

    private final BigDecimal precioBase;

    public BebidaBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    @Override
    public BigDecimal precio() {
        return precioBase;
    }
}