package pe.edu.utp.cumbrecafe.patrones.state;

import org.springframework.stereotype.Component;

import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;

import java.util.List;
import java.util.Map;

@Component
public class MaquinaEstadosPedido {

    private final Map<EstadoPedido, EstadoPedidoState> estados = Map.of(
            EstadoPedido.PENDIENTE, new Pendiente(),
            EstadoPedido.EN_PREPARACION, new EnPreparacion(),
            EstadoPedido.LISTO, new Listo(),
            EstadoPedido.ENTREGADO, new Entregado(),
            EstadoPedido.CANCELADO, new Cancelado());

    public List<EstadoPedido> destinosPermitidos(EstadoPedido actual) {
        return estados.get(actual).destinosPermitidos();
    }

    public void validarTransicion(EstadoPedido actual, EstadoPedido destino) {
        estados.get(actual).validarTransicion(destino);
    }

    private static class Pendiente implements EstadoPedidoState {

        @Override
        public List<EstadoPedido> destinosPermitidos() {
            return List.of(EstadoPedido.EN_PREPARACION, EstadoPedido.CANCELADO);
        }
    }

    private static class EnPreparacion implements EstadoPedidoState {

        @Override
        public List<EstadoPedido> destinosPermitidos() {
            return List.of(EstadoPedido.LISTO, EstadoPedido.CANCELADO);
        }
    }

    private static class Listo implements EstadoPedidoState {

        @Override
        public List<EstadoPedido> destinosPermitidos() {
            return List.of(EstadoPedido.ENTREGADO);
        }
    }

    private static class Entregado implements EstadoPedidoState {

        @Override
        public List<EstadoPedido> destinosPermitidos() {
            return List.of();
        }
    }

    private static class Cancelado implements EstadoPedidoState {

        @Override
        public List<EstadoPedido> destinosPermitidos() {
            return List.of();
        }
    }
}