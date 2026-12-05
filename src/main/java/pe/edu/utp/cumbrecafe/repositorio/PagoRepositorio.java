package pe.edu.utp.cumbrecafe.repositorio;
import pe.edu.utp.cumbrecafe.modelo.Pago;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PagoRepositorio extends JpaRepository<Pago, Long> {
    Optional<Pago> findByPedido_Id(Long pedidoId);
}