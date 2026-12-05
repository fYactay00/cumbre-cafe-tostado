package pe.edu.utp.cumbrecafe.patrones.observer;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import pe.edu.utp.cumbrecafe.modelo.Notificacion;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.repositorio.NotificacionRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.EN_PREPARACION;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.PENDIENTE;

class PublicadorCambioEstadoTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 12, 5, 10, 0);
    private final CambioEstadoPedido evento =
            new CambioEstadoPedido(1L, PENDIENTE, EN_PREPARACION, fecha);

    @Test
    void entregaElEventoATodosLosObservadores() {
        ObservadorCambioEstado primero = mock(ObservadorCambioEstado.class);
        ObservadorCambioEstado segundo = mock(ObservadorCambioEstado.class);
        var publicador = new PublicadorCambioEstado(List.of(primero, segundo));

        publicador.publicar(evento);

        verify(primero).recibir(evento);
        verify(segundo).recibir(evento);
    }

    @Test
    void guardaUnaNotificacionConLosDatosDelCambio() {
        PedidoRepositorio pedidos = mock(PedidoRepositorio.class);
        NotificacionRepositorio notificaciones = mock(NotificacionRepositorio.class);
        when(pedidos.getReferenceById(1L)).thenReturn(new Pedido(fecha));
        var observador = new ObservadorNotificacion(pedidos, notificaciones);
        var publicador = new PublicadorCambioEstado(List.of(observador));

        publicador.publicar(evento);

        var captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones).save(captor.capture());
        Notificacion guardada = captor.getValue();

        assertEquals(PENDIENTE, guardada.getEstadoAnterior());
        assertEquals(EN_PREPARACION, guardada.getEstadoNuevo());
        assertEquals(fecha, guardada.getCreadaEn());
    }
}