package pe.edu.utp.cumbrecafe.patrones.observer;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PublicadorCambioEstado {

    private final List<ObservadorCambioEstado> observadores;

    public PublicadorCambioEstado(List<ObservadorCambioEstado> observadores) {
        this.observadores = List.copyOf(observadores);
    }

    public void publicar(CambioEstadoPedido evento) {
        for (ObservadorCambioEstado observador : observadores) {
            observador.recibir(evento);
        }
    }
}