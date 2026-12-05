package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.patrones.observer.CambioEstadoPedido;
import pe.edu.utp.cumbrecafe.patrones.observer.PublicadorCambioEstado;
import pe.edu.utp.cumbrecafe.patrones.state.MaquinaEstadosPedido;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.NotificacionRepositorio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ServicioCambioEstado {

    private final PedidoRepositorio pedidos;
    private final MaquinaEstadosPedido maquina;
    private final PublicadorCambioEstado publicador;
    private final NotificacionRepositorio notificaciones;

    public ServicioCambioEstado(PedidoRepositorio pedidos, MaquinaEstadosPedido maquina,
                                PublicadorCambioEstado publicador,
                                NotificacionRepositorio notificaciones) {
        this.pedidos = pedidos;
        this.maquina = maquina;
        this.publicador = publicador;
        this.notificaciones = notificaciones;
    }

    public List<EstadoPedido> destinosPermitidos(EstadoPedido estadoActual) {
        return maquina.destinosPermitidos(estadoActual);
    }

    @Transactional
    public void cambiar(Long id, EstadoPedido destino) {
        Pedido pedido = pedidos.buscarParaCambiarEstado(id)
                .orElseThrow(() -> new NoSuchElementException("Pedido no encontrado."));

        EstadoPedido anterior = pedido.getEstado();
        pedido.cambiarEstado(destino, maquina);

        publicador.publicar(new CambioEstadoPedido(
                id, anterior, pedido.getEstado(), LocalDateTime.now().withNano(0)));
    }

    @Transactional(readOnly = true)
    public List<NotificacionVisible> listarNotificaciones(Long pedidoId) {
        return notificaciones.findByPedido_IdOrderByIdDesc(pedidoId).stream()
                .map(notificacion -> new NotificacionVisible(
                        notificacion.getEstadoAnterior(),
                        notificacion.getEstadoNuevo(),
                        notificacion.getCreadaEn()))
                .toList();
    }

    public record NotificacionVisible(
            EstadoPedido estadoAnterior, EstadoPedido estadoNuevo, LocalDateTime creadaEn) {
    }
}