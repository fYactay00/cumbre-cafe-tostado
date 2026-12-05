package pe.edu.utp.cumbrecafe.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "opciones_bebida")
public class OpcionBebida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoOpcionBebida tipo;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal recargo;

    protected OpcionBebida() {
    }

    public Long getId() {
        return id;
    }

    public TipoOpcionBebida getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getRecargo() {
        return recargo;
    }
}