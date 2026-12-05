package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.utp.cumbrecafe.modelo.Categoria;
import pe.edu.utp.cumbrecafe.servicio.CategoriaServicio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CategoriaController {

    private final CategoriaServicio servicio;

    public CategoriaController(CategoriaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/categorias")
    public String listar(Model model) {
        model.addAttribute("categorias", servicio.listar());
        return "categorias/lista";
    }

    @GetMapping("/categorias/nueva")
    public String mostrarFormulario() {
        return "categorias/formulario";
    }

    @PostMapping("/categorias")
    public String registrar(@RequestParam(name = "nombre", defaultValue = "") String nombre,
                            Model model) {
        try {
            servicio.registrar(nombre);
            return "redirect:/categorias";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("nombre", nombre);
            return "categorias/formulario";
        }
    }

    @GetMapping("/categorias/{id}/editar")
    public String mostrarEdicion(@PathVariable Long id, Model model) {
        Categoria categoria = buscarCategoria(id);
        model.addAttribute("categoriaId", id);
        model.addAttribute("nombre", categoria.getNombre());
        return "categorias/formulario";
    }

    @PostMapping("/categorias/{id}")
    public String editar(@PathVariable Long id,
                         @RequestParam(name = "nombre", defaultValue = "") String nombre,
                         Model model) {
        Categoria categoria = buscarCategoria(id);

        try {
            servicio.editar(categoria, nombre);
            return "redirect:/categorias";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("categoriaId", id);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("nombre", nombre);
            return "categorias/formulario";
        }
    }

    @PostMapping("/categorias/{id}/disponibilidad")
    public String cambiarDisponibilidad(
            @PathVariable Long id,
            @RequestParam("disponible") boolean disponible) {
        servicio.cambiarDisponibilidad(buscarCategoria(id), disponible);
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Categoria categoria = buscarCategoria(id);

        try {
            servicio.eliminar(categoria);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute(
                    "error", "No puedes eliminar una categoría con productos asociados.");
        }

        return "redirect:/categorias";
    }

    private Categoria buscarCategoria(Long id) {
        return servicio.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Categoría no encontrada."));
    }
}