package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.utp.cumbrecafe.formulario.PedidoFormulario;
import pe.edu.utp.cumbrecafe.modelo.TipoOpcionBebida;
import pe.edu.utp.cumbrecafe.repositorio.OpcionBebidaRepositorio;
import pe.edu.utp.cumbrecafe.servicio.PedidoServicio;
import pe.edu.utp.cumbrecafe.servicio.ProductoServicio;

@Controller
@RequestMapping("/pedidos/nuevo")
public class PedidoController {

    private final ProductoServicio productos;
    private final OpcionBebidaRepositorio opciones;
    private final PedidoServicio pedidos;

    public PedidoController(ProductoServicio productos, OpcionBebidaRepositorio opciones,
                            PedidoServicio pedidos) {
        this.productos = productos;
        this.opciones = opciones;
        this.pedidos = pedidos;
    }

    @GetMapping
    public String nuevo(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario, Model model) {
        return mostrarFormulario(model);
    }

    @PostMapping(params = "accion=agregar")
    public String agregarLinea(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                               BindingResult resultado, Model model) {
        if (!resultado.hasErrors()) {
            formulario.getLineas().add(new PedidoFormulario.Linea());
        }
        return mostrarFormulario(model);
    }

    @PostMapping(params = "quitar")
    public String quitarLinea(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                              BindingResult resultado, @RequestParam("quitar") int indice,
                              Model model) {
        var lineas = formulario.getLineas();
        if (!resultado.hasErrors() && lineas.size() > 1 && indice >= 0 && indice < lineas.size()) {
            lineas.remove(indice);
        }
        return mostrarFormulario(model);
    }

    @PostMapping(params = "accion=calcular")
    public String calcular(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                           BindingResult resultado, Model model) {
        if (!resultado.hasErrors()) {
            var solicitudes = formulario.getLineas().stream()
                    .map(linea -> new PedidoServicio.SolicitudLinea(
                            linea.getProductoId(), linea.getCantidad(), linea.getTamanoId(),
                            linea.getLecheId(), linea.getExtraId()))
                    .toList();

            try {
                model.addAttribute("resumen", pedidos.calcular(solicitudes));
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }

        return mostrarFormulario(model);
    }

    private String mostrarFormulario(Model model) {
        model.addAttribute("productos", productos.listar().stream()
                .filter(producto -> producto.isDisponible() && producto.getCategoria().isDisponible())
                .toList());
        model.addAttribute("tamanos", opciones.findByTipoOrderByRecargoAscNombreAsc(TipoOpcionBebida.TAMANO));
        model.addAttribute("leches", opciones.findByTipoOrderByRecargoAscNombreAsc(TipoOpcionBebida.LECHE));
        model.addAttribute("extras", opciones.findByTipoOrderByRecargoAscNombreAsc(TipoOpcionBebida.EXTRA));
        return "pedidos/formulario";
    }
}