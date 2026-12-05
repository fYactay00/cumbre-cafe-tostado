package pe.edu.utp.cumbrecafe.patrones.factorymethod;

import pe.edu.utp.cumbrecafe.modelo.Pago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;

import java.time.LocalDateTime;

public interface RegistradorPago {

    Pago registrar(Pedido pedido, LocalDateTime fecha);
}