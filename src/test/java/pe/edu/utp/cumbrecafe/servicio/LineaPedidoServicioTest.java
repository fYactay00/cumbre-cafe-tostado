package pe.edu.utp.cumbrecafe.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.cumbrecafe.modelo.Categoria;
import pe.edu.utp.cumbrecafe.modelo.OpcionBebida;
import pe.edu.utp.cumbrecafe.modelo.Producto;
import pe.edu.utp.cumbrecafe.modelo.TipoOpcionBebida;
import pe.edu.utp.cumbrecafe.repositorio.OpcionBebidaRepositorio;
import pe.edu.utp.cumbrecafe.repositorio.ProductoRepositorio;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LineaPedidoServicioTest {

    private ProductoRepositorio productos;
    private OpcionBebidaRepositorio opciones;
    private LineaPedidoServicio servicio;

    @BeforeEach
    void preparar() {
        productos = mock(ProductoRepositorio.class);
        opciones = mock(OpcionBebidaRepositorio.class);
        servicio = new LineaPedidoServicio(productos, opciones);
    }

    @Test
    void calculaElSubtotalDeDosBebidasPersonalizadas() {
        prepararProducto(true);
        prepararOpcion(2L, TipoOpcionBebida.TAMANO, "2.00");
        prepararOpcion(3L, TipoOpcionBebida.LECHE, "1.00");
        prepararOpcion(4L, TipoOpcionBebida.EXTRA, "2.50");

        var linea = servicio.calcular(1L, 2, 2L, 3L, 4L);

        assertEquals(new BigDecimal("15.00"), linea.precioUnitario());
        assertEquals(new BigDecimal("30.00"), linea.subtotal());
    }

    @Test
    void calculaUnProductoSinPersonalizacion() {
        prepararProducto(false);

        var linea = servicio.calcular(1L, 2, null, null, null);

        assertEquals(new BigDecimal("19.00"), linea.subtotal());
    }

    @Test
    void rechazaUnaCantidadDeCero() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcular(1L, 0, null, null, null));
    }

    @Test
    void rechazaUnProductoConCategoriaInactiva() {
        Producto producto = prepararProducto(true);
        producto.getCategoria().cambiarDisponibilidad(false);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcular(1L, 1, null, null, null));
    }

    @Test
    void rechazaPersonalizarUnProductoQueNoEsBebida() {
        prepararProducto(false);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.calcular(1L, 1, 2L, null, null));
    }

    @Test
    void exigeTamanoParaUnaBebida() {
        prepararProducto(true);

        var error = assertThrows(IllegalArgumentException.class,
                () -> servicio.calcular(1L, 1, null, 3L, null));

        assertEquals("Selecciona tamaño para la bebida.", error.getMessage());
    }

    @Test
    void rechazaUnaOpcionDeLecheEnElCampoTamano() {
        prepararProducto(true);
        prepararOpcion(3L, TipoOpcionBebida.LECHE, "1.00");

        var error = assertThrows(IllegalArgumentException.class,
                () -> servicio.calcular(1L, 1, 3L, 3L, null));

        assertEquals("La opción de tamaño no es válida.", error.getMessage());
    }

    private Producto prepararProducto(boolean bebida) {
        Categoria categoria = new Categoria("Categoría de prueba");
        Producto producto = new Producto(categoria, "Producto de prueba", new BigDecimal("9.50"), bebida);
        when(productos.findById(1L)).thenReturn(Optional.of(producto));
        return producto;
    }

    private void prepararOpcion(Long id, TipoOpcionBebida tipo, String recargo) {
        OpcionBebida opcion = mock(OpcionBebida.class);
        when(opcion.getTipo()).thenReturn(tipo);
        when(opcion.getRecargo()).thenReturn(new BigDecimal(recargo));
        when(opciones.findById(id)).thenReturn(Optional.of(opcion));
    }
}