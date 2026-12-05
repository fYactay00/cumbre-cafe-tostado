package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoServicio {

    private final LineaPedidoServicio lineaPedidoServicio;

    public PedidoServicio(LineaPedidoServicio lineaPedidoServicio) {
        this.lineaPedidoServicio = lineaPedidoServicio;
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
}