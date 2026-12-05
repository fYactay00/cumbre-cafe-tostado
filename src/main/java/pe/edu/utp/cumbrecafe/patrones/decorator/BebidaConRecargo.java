package pe.edu.utp.cumbrecafe.patrones.decorator;

import java.math.BigDecimal;

public class BebidaConRecargo implements Bebida {

    private final Bebida bebida;
    private final BigDecimal recargo;

    public BebidaConRecargo(Bebida bebida, BigDecimal recargo) {
        this.bebida = bebida;
        this.recargo = recargo;
    }

    @Override
    public BigDecimal precio() {
        return bebida.precio().add(recargo);
    }
}