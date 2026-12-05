package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.utp.cumbrecafe.servicio.CategoriaServicio;
import pe.edu.utp.cumbrecafe.servicio.ProductoServicio;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.utp.cumbrecafe.modelo.Producto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductoController {

    private final ProductoServicio servicio;
    private final CategoriaServicio categoriaServicio;

    public ProductoController(ProductoServicio servicio, CategoriaServicio categoriaServicio) {
        this.servicio = servicio;
        this.categoriaServicio = categoriaServicio;
    }

    @GetMapping("/productos")
    public String listar(Model model) {
        model.addAttribute("productos", servicio.listar());
        return "productos/lista";
    }

    @GetMapping("/productos/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("categorias", categoriaServicio.listar());
        return "productos/formulario";
    }

    @PostMapping("/productos")
    public String registrar(
            @RequestParam(name = "nombre", defaultValue = "") String nombre,
            @RequestParam(name = "precioBase", defaultValue = "") String precioBase,
            @RequestParam(name = "categoriaId", required = false) Long categoriaId,
            @RequestParam(name = "bebida", defaultValue = "false") boolean bebida,
            Model model) {
        try {
            servicio.registrar(nombre, precioBase, categoriaId, bebida);
            return "redirect:/productos";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("nombre", nombre);
            model.addAttribute("precioBase", precioBase);
            model.addAttribute("categoriaId", categoriaId);
            model.addAttribute("bebida", bebida);
            return mostrarFormulario(model);
        }
    }

    @GetMapping("/productos/{id}/editar")
    public String mostrarEdicion(@PathVariable Long id, Model model) {
        Producto producto = buscarProducto(id);
        model.addAttribute("productoId", id);
        model.addAttribute("nombre", producto.getNombre());
        model.addAttribute("precioBase", producto.getPrecioBase().toPlainString());
        model.addAttribute("categoriaId", producto.getCategoria().getId());
        model.addAttribute("bebida", producto.isBebida());
        return mostrarFormulario(model);
    }

    @PostMapping("/productos/{id}")
    public String editar(
            @PathVariable Long id,
            @RequestParam(name = "nombre", defaultValue = "") String nombre,
            @RequestParam(name = "precioBase", defaultValue = "") String precioBase,
            @RequestParam(name = "categoriaId", required = false) Long categoriaId,
            @RequestParam(name = "bebida", defaultValue = "false") boolean bebida,
            Model model) {
        Producto producto = buscarProducto(id);

        try {
            servicio.editar(producto, nombre, precioBase, categoriaId, bebida);
            return "redirect:/productos";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("productoId", id);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("nombre", nombre);
            model.addAttribute("precioBase", precioBase);
            model.addAttribute("categoriaId", categoriaId);
            model.addAttribute("bebida", bebida);
            return mostrarFormulario(model);
        }
    }

    @PostMapping("/productos/{id}/disponibilidad")
    public String cambiarDisponibilidad(
            @PathVariable Long id,
            @RequestParam("disponible") boolean disponible) {
        servicio.cambiarDisponibilidad(buscarProducto(id), disponible);
        return "redirect:/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Producto producto = buscarProducto(id);

        try {
            servicio.eliminar(producto);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute(
                    "error", "No puedes eliminar un producto que ya figura en un pedido.");
        }

        return "redirect:/productos";
    }

    private Producto buscarProducto(Long id) {
        return servicio.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }
}