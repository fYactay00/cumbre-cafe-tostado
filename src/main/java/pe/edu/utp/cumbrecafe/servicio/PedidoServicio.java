package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.cumbrecafe.modelo.MetodoPago;
import pe.edu.utp.cumbrecafe.modelo.Pedido;
import pe.edu.utp.cumbrecafe.patrones.factorymethod.CreadorPago;
import pe.edu.utp.cumbrecafe.repositorio.PagoRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.PedidoRepositorio;
import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;
import pe.edu.utp.cumbrecafe.modelo.OpcionBebida;
import pe.edu.utp.cumbrecafe.modelo.Pago;

import java.util.Optional;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoServicio {

    private final LineaPedidoServicio lineaPedidoServicio;
    private final PedidoRepositorio pedidoRepositorio;
    private final PagoRepositorio pagoRepositorio;
    private final List<CreadorPago> creadoresPago;

    public PedidoServicio(LineaPedidoServicio lineaPedidoServicio,
                          PedidoRepositorio pedidoRepositorio,
                          PagoRepositorio pagoRepositorio,
                          List<CreadorPago> creadoresPago) {
        this.lineaPedidoServicio = lineaPedidoServicio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.pagoRepositorio = pagoRepositorio;
        this.creadoresPago = creadoresPago;
    }

    @Transactional
    public Long guardar(List<SolicitudLinea> solicitudes, MetodoPago metodoPago) {
        if (metodoPago == null) {
            throw new IllegalArgumentException("Selecciona un método de pago.");
        }

        CreadorPago creador = creadoresPago.stream()
                .filter(candidato -> candidato.metodo() == metodoPago)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El método de pago no está disponible."));

        Resumen resumen = calcular(solicitudes);
        LocalDateTime fecha = LocalDateTime.now().withNano(0);
        Pedido pedido = new Pedido(fecha);

        for (var linea : resumen.lineas()) {
            pedido.agregarDetalle(linea.producto(), linea.cantidad(), linea.precioUnitario(),
                    linea.tamano(), linea.leche(), linea.extra());
        }

        Pedido guardado = pedidoRepositorio.save(pedido);
        pagoRepositorio.save(creador.registrar(guardado, fecha));
        return guardado.getId();
    }

    public Resumen calcular(List<SolicitudLinea> solicitudes) {
        if (solicitudes.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto al pedido.");
        }

        List<LineaPedidoServicio.LineaCalculada> lineas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (SolicitudLinea solicitud : solicitudes) {
            try {
                var linea = lineaPedidoServicio.calcular(
                        solicitud.productoId(), solicitud.cantidad(),
                        solicitud.tamanoId(), solicitud.lecheId(), solicitud.extraId());
                lineas.add(linea);
                total = total.add(linea.subtotal());
            } catch (IllegalArgumentException ex) {
                int numeroLinea = lineas.size() + 1;
                throw new IllegalArgumentException(
                        "Línea " + numeroLinea + ": " + ex.getMessage(), ex);
            }
        }

        return new Resumen(List.copyOf(lineas), total);
    }

    public record SolicitudLinea(
            Long productoId, Integer cantidad, Long tamanoId, Long lecheId, Long extraId) {
    }

    public record Resumen(List<LineaPedidoServicio.LineaCalculada> lineas, BigDecimal total) {
    }

    @Transactional(readOnly = true)
    public List<FilaHistorial> listarHistorial() {
        return pedidoRepositorio.findAllByOrderByIdDesc().stream()
                .map(pedido -> new FilaHistorial(
                        pedido.getId(), pedido.getCreadoEn(), pedido.getEstado(), pedido.calcularTotal()))
                .toList();
    }

    public record FilaHistorial(Long id, LocalDateTime creadoEn, EstadoPedido estado, BigDecimal total) {
    }

    @Transactional(readOnly = true)
    public Optional<DetalleHistorial> consultarDetalle(Long id) {
        return pedidoRepositorio.findDetalleById(id).map(pedido -> {
            MetodoPago metodoPago = pagoRepositorio.findByPedido_Id(id)
                    .map(Pago::getMetodo)
                    .orElse(null);

            List<LineaHistorial> lineas = pedido.getDetalles().stream()
                    .map(detalle -> new LineaHistorial(
                            detalle.getProducto().getNombre(),
                            detalle.getCantidad(),
                            detalle.getPrecioUnitario(),
                            detalle.calcularSubtotal(),
                            nombreOpcion(detalle.getTamano()),
                            nombreOpcion(detalle.getLeche()),
                            nombreOpcion(detalle.getExtra())))
                    .toList();

            return new DetalleHistorial(
                    pedido.getId(), pedido.getCreadoEn(), pedido.getEstado(),
                    metodoPago, lineas, pedido.calcularTotal());
        });
    }

    private String nombreOpcion(OpcionBebida opcion) {
        return opcion == null ? null : opcion.getNombre();
    }

    public record DetalleHistorial(
            Long id, LocalDateTime creadoEn, EstadoPedido estado, MetodoPago metodoPago,
            List<LineaHistorial> lineas, BigDecimal total) {
    }

    public record LineaHistorial(
            String producto, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal,
            String tamano, String leche, String extra) {
    }
}