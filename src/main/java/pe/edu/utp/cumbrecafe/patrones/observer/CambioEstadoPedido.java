package pe.edu.utp.cumbrecafe.patrones.observer;

import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;

import java.time.LocalDateTime;

public record CambioEstadoPedido(
        Long pedidoId,
        EstadoPedido estadoAnterior,
        EstadoPedido estadoNuevo,
        LocalDateTime ocurridoEn) {
}