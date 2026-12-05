package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @GetMapping("/")
    public String mostrarInicio(Model model) {
        model.addAttribute("nombreCafeteria", "Cumbre Café Tostado");
        return "inicio";
    }
}