package pe.edu.utp.cumbrecafe.controlador;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.edu.utp.cumbrecafe.patrones.singleton.ConfiguracionTienda;

@ControllerAdvice
public class ConfiguracionVistas {

    @ModelAttribute("tienda")
    public ConfiguracionTienda tienda() {
        return ConfiguracionTienda.getInstancia();
    }
}