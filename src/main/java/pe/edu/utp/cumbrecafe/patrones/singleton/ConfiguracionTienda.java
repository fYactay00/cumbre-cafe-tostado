package pe.edu.utp.cumbrecafe.patrones.singleton;

public final class ConfiguracionTienda {

    private static final ConfiguracionTienda INSTANCIA = new ConfiguracionTienda();

    private final String nombre = "Cumbre Café Tostado";
    private final String simboloMoneda = "S/";

    private ConfiguracionTienda() {
    }

    public static ConfiguracionTienda getInstancia() {
        return INSTANCIA;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSimboloMoneda() {
        return simboloMoneda;
    }
}