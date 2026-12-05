package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.stereotype.Service;
import pe.edu.utp.cumbrecafe.modelo.OpcionBebida;
import pe.edu.utp.cumbrecafe.modelo.Producto;
import pe.edu.utp.cumbrecafe.modelo.TipoOpcionBebida;
import pe.edu.utp.cumbrecafe.patrones.decorator.Bebida;
import pe.edu.utp.cumbrecafe.patrones.decorator.BebidaBase;
import pe.edu.utp.cumbrecafe.patrones.decorator.BebidaConRecargo;
import pe.edu.utp.cumbrecafe.repositorio.OpcionBebidaRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.ProductoRepositorio;

import java.math.BigDecimal;

@Service
public class LineaPedidoServicio {

    private static final BigDecimal PRECIO_UNITARIO_MAXIMO = new BigDecimal("99999999.99");

    private final ProductoRepositorio productos;
    private final OpcionBebidaRepositorio opciones;

    public LineaPedidoServicio(ProductoRepositorio productos, OpcionBebidaRepositorio opciones) {
        this.productos = productos;
        this.opciones = opciones;
    }

    public LineaCalculada calcular(Long productoId, Integer cantidad,
                                   Long tamanoId, Long lecheId, Long extraId) {
        if (productoId == null) {
            throw new IllegalArgumentException("Selecciona un producto.");
        }

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

        if (!producto.isDisponible() || !producto.getCategoria().isDisponible()) {
            throw new IllegalArgumentException("El producto no está disponible: " + producto.getNombre());
        }

        if (!producto.isBebida()) {
            if (tamanoId != null || lecheId != null || extraId != null) {
                throw new IllegalArgumentException("Solo las bebidas admiten personalización.");
            }
            return new LineaCalculada(producto, cantidad, producto.getPrecioBase(), null, null, null);
        }

        OpcionBebida tamano = buscarOpcion(tamanoId, TipoOpcionBebida.TAMANO, "tamaño");
        OpcionBebida leche = buscarOpcion(lecheId, TipoOpcionBebida.LECHE, "tipo de leche");
        OpcionBebida extra = extraId == null
                ? null
                : buscarOpcion(extraId, TipoOpcionBebida.EXTRA, "extra");

        Bebida bebida = new BebidaBase(producto.getPrecioBase());
        bebida = new BebidaConRecargo(bebida, tamano.getRecargo());
        bebida = new BebidaConRecargo(bebida, leche.getRecargo());

        if (extra != null) {
            bebida = new BebidaConRecargo(bebida, extra.getRecargo());
        }

        BigDecimal precioUnitario = bebida.precio();
        if (precioUnitario.compareTo(PRECIO_UNITARIO_MAXIMO) > 0) {
            throw new IllegalArgumentException("El precio con recargos supera el máximo permitido.");
        }

        return new LineaCalculada(producto, cantidad, precioUnitario, tamano, leche, extra);
    }

    private OpcionBebida buscarOpcion(Long id, TipoOpcionBebida tipo, String etiqueta) {
        if (id == null) {
            throw new IllegalArgumentException("Selecciona " + etiqueta + " para la bebida.");
        }

        return opciones.findById(id)
                .filter(opcion -> opcion.getTipo() == tipo)
                .orElseThrow(() -> new IllegalArgumentException("La opción de " + etiqueta + " no es válida."));
    }

    public record LineaCalculada(
            Producto producto,
            int cantidad,
            BigDecimal precioUnitario,
            OpcionBebida tamano,
            OpcionBebida leche,
            OpcionBebida extra) {

        public BigDecimal subtotal() {
            return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        }
    }
}