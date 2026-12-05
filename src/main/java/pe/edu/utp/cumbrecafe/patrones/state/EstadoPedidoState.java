package pe.edu.utp.cumbrecafe.patrones.state;

import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;

import java.util.List;

interface EstadoPedidoState {

    List<EstadoPedido> destinosPermitidos();

    default void validarTransicion(EstadoPedido destino) {
        if (destino == null) {
            throw new IllegalArgumentException("Selecciona el nuevo estado del pedido.");
        }

        if (!destinosPermitidos().contains(destino)) {
            throw new IllegalArgumentException(
                    "El pedido no puede pasar a " + destino.getEtiqueta() + " desde su estado actual.");
        }
    }
}