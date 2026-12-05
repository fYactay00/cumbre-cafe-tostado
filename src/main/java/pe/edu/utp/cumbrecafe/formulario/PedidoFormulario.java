package pe.edu.utp.cumbrecafe.formulario;

import pe.edu.utp.cumbrecafe.modelo.MetodoPago;

import java.util.ArrayList;
import java.util.List;

public class PedidoFormulario {

    private final List<Linea> lineas = new ArrayList<>();

    public PedidoFormulario() {
        lineas.add(new Linea());
    }

    public List<Linea> getLineas() {
        return lineas;
    }

    private MetodoPago metodoPago;

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public static class Linea {

        private Long productoId;
        private Integer cantidad = 1;
        private Long tamanoId;
        private Long lecheId;
        private Long extraId;

        public Long getProductoId() {
            return productoId;
        }

        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }

        public Long getTamanoId() {
            return tamanoId;
        }

        public void setTamanoId(Long tamanoId) {
            this.tamanoId = tamanoId;
        }

        public Long getLecheId() {
            return lecheId;
        }

        public void setLecheId(Long lecheId) {
            this.lecheId = lecheId;
        }

        public Long getExtraId() {
            return extraId;
        }

        public void setExtraId(Long extraId) {
            this.extraId = extraId;
        }
    }
}