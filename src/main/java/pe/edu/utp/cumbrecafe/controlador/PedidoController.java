package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.utp.cumbrecafe.formulario.PedidoFormulario;
import pe.edu.utp.cumbrecafe.modelo.TipoOpcionBebida;
import pe.edu.utp.cumbrecafe.repositorio.OpcionBebidaRepositorio;
import pe.edu.utp.cumbrecafe.servicio.PedidoServicio;
import pe.edu.utp.cumbrecafe.servicio.ProductoServicio;
import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;
import pe.edu.utp.cumbrecafe.servicio.ServicioCambioEstado;
import pe.edu.utp.cumbrecafe.patrones.facade.PedidoFacade;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final ProductoServicio productos;
    private final OpcionBebidaRepositorio opciones;
    private final PedidoServicio pedidos;
    private final ServicioCambioEstado cambios;
    private final PedidoFacade fachada;

    public PedidoController(ProductoServicio productos, OpcionBebidaRepositorio opciones,
                            PedidoServicio pedidos, ServicioCambioEstado cambios,
                            PedidoFacade fachada) {
        this.productos = productos;
        this.opciones = opciones;
        this.pedidos = pedidos;
        this.cambios = cambios;
        this.fachada = fachada;
    }

    @GetMapping("/nuevo")
    public String nuevo(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario, Model model) {
        model.addAttribute("restaurarBorrador", true);
        return mostrarFormulario(model);
    }

    @PostMapping(value = "/nuevo", params = "accion=agregar")
    public String agregarLinea(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                               BindingResult resultado, Model model) {
        if (!resultado.hasErrors()) {
            formulario.getLineas().add(new PedidoFormulario.Linea());
        }
        return mostrarFormulario(model);
    }

    @PostMapping(value = "/nuevo", params = "quitar")
    public String quitarLinea(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                              BindingResult resultado, @RequestParam("quitar") int indice,
                              Model model) {
        var lineas = formulario.getLineas();
        if (!resultado.hasErrors() && lineas.size() > 1 && indice >= 0 && indice < lineas.size()) {
            lineas.remove(indice);
        }
        return mostrarFormulario(model);
    }

    @PostMapping(value = "/nuevo", params = "accion=calcular")
    public String calcular(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                           BindingResult resultado, Model model) {
        if (!resultado.hasErrors()) {
            try {
                model.addAttribute("resumen", pedidos.calcular(solicitudesDe(formulario)));
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }

        return mostrarFormulario(model);
    }

    @PostMapping(value = "/nuevo", params = "accion=guardar")
    public String guardar(@ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                          BindingResult resultado, Model model, RedirectAttributes redirectAttributes) {
        if (resultado.hasErrors()) {
            return mostrarFormulario(model);
        }

        try {
            Long pedidoId = fachada.registrar(solicitudesDe(formulario), formulario.getMetodoPago());
            redirectAttributes.addFlashAttribute("confirmacion", "Pedido #" + pedidoId + " registrado.");
            redirectAttributes.addFlashAttribute("pedidoGuardado", true);
            return "redirect:/pedidos/" + pedidoId;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return mostrarFormulario(model);
        }
    }

    private java.util.List<PedidoServicio.SolicitudLinea> solicitudesDe(PedidoFormulario formulario) {
        return formulario.getLineas().stream()
                .map(linea -> new PedidoServicio.SolicitudLinea(
                        linea.getProductoId(), linea.getCantidad(), linea.getTamanoId(),
                        linea.getLecheId(), linea.getExtraId()))
                .toList();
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

    @GetMapping
    public String historial(Model model) {
        model.addAttribute("pedidos", pedidos.listarHistorial());
        return "pedidos/historial";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        var pedido = pedidos.consultarDetalle(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado."));

        model.addAttribute("pedido", pedido);
        model.addAttribute("destinos", cambios.destinosPermitidos(pedido.estado()));
        model.addAttribute("notificaciones", cambios.listarNotificaciones(id));
        return "pedidos/detalle";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam(name = "estado", required = false) EstadoPedido destino,
            RedirectAttributes redirectAttributes) {
        try {
            cambios.cambiar(id, destino);
            redirectAttributes.addFlashAttribute("confirmacion", "Estado actualizado.");
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/pedidos/" + id;
    }
}