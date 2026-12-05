package pe.edu.utp.cumbrecafe.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "precio_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioBase;

    @Column(name = "es_bebida", nullable = false)
    private boolean bebida;

    @Column(nullable = false)
    private boolean disponible = true;

    protected Producto() {
    }

    public Producto(Categoria categoria, String nombre, BigDecimal precioBase, boolean bebida) {
        actualizarDatos(categoria, nombre, precioBase, bebida);
    }

    public void actualizarDatos(Categoria categoria, String nombre, BigDecimal precioBase, boolean bebida) {
        this.categoria = categoria;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.bebida = bebida;
    }

    public Long getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public boolean isBebida() {
        return bebida;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void cambiarDisponibilidad(boolean disponible) {
        this.disponible = disponible;
    }
}