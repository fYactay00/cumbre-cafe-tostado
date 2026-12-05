package pe.edu.utp.cumbrecafe.patrones.observer;

import org.springframework.stereotype.Component;

import pe.edu.utp.cumbrecafe.modelo.Notificacion;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.repositorio.NotificacionRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;

@Component
public class ObservadorNotificacion implements ObservadorCambioEstado {

    private final PedidoRepositorio pedidos;
    private final NotificacionRepositorio notificaciones;

    public ObservadorNotificacion(PedidoRepositorio pedidos, NotificacionRepositorio notificaciones) {
        this.pedidos = pedidos;
        this.notificaciones = notificaciones;
    }

    @Override
    public void recibir(CambioEstadoPedido evento) {
        Pedido pedido = pedidos.getReferenceById(evento.pedidoId());
        Notificacion notificacion = new Notificacion(
                pedido, evento.estadoAnterior(), evento.estadoNuevo(), evento.ocurridoEn());
        notificaciones.save(notificacion);
    }
}