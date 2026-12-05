package pe.edu.utp.cumbrecafe.patrones.facade;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.utp.cumbrecafe.modelo.Categoria;
import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.modelo.Producto;
import pe.edu.utp.cumbrecafe.patrones.factorymethod.CreadorPagoEfectivo;
import pe.edu.utp.cumbrecafe.repositorio.PagoRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;
import pe.edu.utp.cumbrecafe.servicio.LineaPedidoServicio;
import pe.edu.utp.cumbrecafe.servicio.PedidoServicio;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PedidoFacadeTest {

    private final PedidoServicio calculo = mock(PedidoServicio.class);
    private final PedidoRepositorio pedidos = mock(PedidoRepositorio.class);
    private final PagoRepositorio pagos = mock(PagoRepositorio.class);
    private final PedidoFacade fachada =
            new PedidoFacade(calculo, pedidos, pagos, List.of(new CreadorPagoEfectivo()));

    private final List<PedidoServicio.SolicitudLinea> solicitudes =
            List.of(new PedidoServicio.SolicitudLinea(1L, 2, null, null, null));

    @Test
    void calculaYGuardaElPedidoConSuPago() {
        Producto brownie = new Producto(
                new Categoria("Postres"), "Brownie", new BigDecimal("6.00"), false);
        var linea = new LineaPedidoServicio.LineaCalculada(
                brownie, 2, new BigDecimal("6.00"), null, null, null);
        when(calculo.calcular(solicitudes))
                .thenReturn(new PedidoServicio.Resumen(List.of(linea), new BigDecimal("12.00")));

        Pedido guardado = mock(Pedido.class);
        when(guardado.getId()).thenReturn(42L);
        when(pedidos.save(any(Pedido.class))).thenReturn(guardado);

        Long id = fachada.registrar(solicitudes, MetodoPago.EFECTIVO);

        var pedido = ArgumentCaptor.forClass(Pedido.class);
        var pago = ArgumentCaptor.forClass(Pago.class);
        var orden = inOrder(calculo, pedidos, pagos);
        orden.verify(calculo).calcular(solicitudes);
        orden.verify(pedidos).save(pedido.capture());
        orden.verify(pagos).save(pago.capture());

        assertEquals(Long.valueOf(42), id);
        assertEquals(new BigDecimal("12.00"), pedido.getValue().calcularTotal());
        assertEquals(MetodoPago.EFECTIVO, pago.getValue().getMetodo());
        assertSame(guardado, pago.getValue().getPedido());
    }

    @Test
    void rechazaUnPedidoSinMetodoDePago() {
        assertThrows(IllegalArgumentException.class, () -> fachada.registrar(solicitudes, null));

        verifyNoInteractions(calculo, pedidos, pagos);
    }

    @Test
    void evitaGuardarCuandoFallaElCalculo() {
        when(calculo.calcular(solicitudes))
                .thenThrow(new IllegalArgumentException("El producto no está disponible."));

        assertThrows(IllegalArgumentException.class,
                () -> fachada.registrar(solicitudes, MetodoPago.EFECTIVO));

        verifyNoInteractions(pedidos, pagos);
    }
}