package pe.edu.utp.cumbrecafe.patrones.factorymethod;

import org.springframework.stereotype.Component;

import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;

import java.time.LocalDateTime;

@Component
public class CreadorPagoTarjeta extends CreadorPago {

    @Override
    public MetodoPago metodo() {
        return MetodoPago.TARJETA;
    }

    @Override
    protected RegistradorPago crearRegistrador() {
        return new RegistradorTarjeta();
    }

    private static class RegistradorTarjeta implements RegistradorPago {

        @Override
        public Pago registrar(Pedido pedido, LocalDateTime fecha) {
            return new Pago(pedido, MetodoPago.TARJETA, fecha);
        }
    }
}