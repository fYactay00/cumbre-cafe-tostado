package pe.edu.utp.cumbrecafe.patrones.factorymethod;

import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;

import java.time.LocalDateTime;

public abstract class CreadorPago {

    public abstract MetodoPago metodo();

    protected abstract RegistradorPago crearRegistrador();

    public Pago registrar(Pedido pedido, LocalDateTime fecha) {
        return crearRegistrador().registrar(pedido, fecha);
    }
}