package pe.edu.utp.cumbrecafe.patrones.facade;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.patrones.factorymethod.CreadorPago;
import pe.edu.utp.cumbrecafe.repositorio.PagoRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;
import pe.edu.utp.cumbrecafe.servicio.PedidoServicio;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoFacade {

    private final PedidoServicio calculoPedidos;
    private final PedidoRepositorio pedidos;
    private final PagoRepositorio pagos;
    private final List<CreadorPago> creadoresPago;

    public PedidoFacade(PedidoServicio calculoPedidos, PedidoRepositorio pedidos,
                        PagoRepositorio pagos, List<CreadorPago> creadoresPago) {
        this.calculoPedidos = calculoPedidos;
        this.pedidos = pedidos;
        this.pagos = pagos;
        this.creadoresPago = creadoresPago;
    }

    @Transactional
    public Long registrar(List<PedidoServicio.SolicitudLinea> solicitudes, MetodoPago metodoPago) {
        if (metodoPago == null) {
            throw new IllegalArgumentException("Selecciona un método de pago.");
        }

        CreadorPago creador = creadoresPago.stream()
                .filter(candidato -> candidato.metodo() == metodoPago)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El método de pago no está disponible."));

        PedidoServicio.Resumen resumen = calculoPedidos.calcular(solicitudes);
        LocalDateTime fecha = LocalDateTime.now().withNano(0);
        Pedido pedido = new Pedido(fecha);

        for (var linea : resumen.lineas()) {
            pedido.agregarDetalle(linea.producto(), linea.cantidad(), linea.precioUnitario(),
                    linea.tamano(), linea.leche(), linea.extra());
        }

        Pedido guardado = pedidos.save(pedido);
        pagos.save(creador.registrar(guardado, fecha));
        return guardado.getId();
    }
}