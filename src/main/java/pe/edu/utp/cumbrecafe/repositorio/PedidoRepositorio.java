package pe.edu.utp.cumbrecafe.repositorio;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.cumbrecafe.modelo.Pedido;

import java.util.List;
import java.util.Optional;

public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {
            "detalles", "detalles.producto", "detalles.tamano", "detalles.leche", "detalles.extra"
    })
    Optional<Pedido> findDetalleById(Long id);
}