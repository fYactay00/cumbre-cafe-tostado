package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.stereotype.Service;
import pe.edu.utp.cumbrecafe.modelo.Categoria;
import pe.edu.utp.cumbrecafe.modelo.Producto;
import pe.edu.utp.cumbrecafe.repositorio.ProductoRepositorio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoServicio {

    private final ProductoRepositorio repositorio;
    private final CategoriaServicio categoriaServicio;

    public ProductoServicio(ProductoRepositorio repositorio, CategoriaServicio categoriaServicio) {
        this.repositorio = repositorio;
        this.categoriaServicio = categoriaServicio;
    }

    public List<Producto> listar() {
        return repositorio.findAllByOrderByNombreAsc();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public void registrar(String nombre, String precioBase, Long categoriaId, boolean bebida) {
        String nombreLimpio = validarNombre(nombre);
        BigDecimal precio = validarPrecio(precioBase);
        Categoria categoria = buscarCategoria(categoriaId);

        repositorio.save(new Producto(categoria, nombreLimpio, precio, bebida));
    }

    public void editar(Producto producto, String nombre, String precioBase,
                       Long categoriaId, boolean bebida) {
        String nombreLimpio = validarNombre(nombre);
        BigDecimal precio = validarPrecio(precioBase);
        Categoria categoria = buscarCategoria(categoriaId);

        producto.actualizarDatos(categoria, nombreLimpio, precio, bebida);
        repositorio.save(producto);
    }

    public void cambiarDisponibilidad(Producto producto, boolean disponible) {
        producto.cambiarDisponibilidad(disponible);
        repositorio.save(producto);
    }

    public void eliminar(Producto producto) {
        repositorio.delete(producto);
    }

    private String validarNombre(String nombre) {
        String nombreLimpio = nombre.strip();
        if (nombreLimpio.isEmpty() || nombreLimpio.length() > 120) {
            throw new IllegalArgumentException("Escribe un nombre de entre 1 y 120 caracteres.");
        }

        return nombreLimpio;
    }

    private BigDecimal validarPrecio(String precioBase) {
        String importe = precioBase.strip().replace(',', '.');
        if (!importe.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException(
                    "Ingresa un precio entre 0 y 99999999.99, con hasta dos decimales.");
        }

        return new BigDecimal(importe);
    }

    private Categoria buscarCategoria(Long categoriaId) {
        if (categoriaId == null) {
            throw new IllegalArgumentException("Selecciona una categoría.");
        }

        return categoriaServicio.buscarPorId(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría seleccionada no existe."));
    }
}