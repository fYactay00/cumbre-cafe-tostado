package pe.edu.utp.cumbrecafe.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import pe.edu.utp.cumbrecafe.patrones.state.MaquinaEstadosPedido;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.PERSIST)
    @OrderBy("id ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public void agregarDetalle(Producto producto, int cantidad, BigDecimal precioUnitario,
                               OpcionBebida tamano, OpcionBebida leche, OpcionBebida extra) {
        detalles.add(new DetallePedido(this, producto, cantidad, precioUnitario, tamano, leche, extra));
    }

    public BigDecimal calcularTotal() {
        return detalles.stream()
                .map(DetallePedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public List<DetallePedido> getDetalles() {
        return List.copyOf(detalles);
    }

    public void cambiarEstado(EstadoPedido destino, MaquinaEstadosPedido maquina) {
        maquina.validarTransicion(estado, destino);
        estado = destino;
    }
}