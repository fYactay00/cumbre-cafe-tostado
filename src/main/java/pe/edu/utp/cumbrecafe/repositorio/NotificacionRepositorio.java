package pe.edu.utp.cumbrecafe.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.cumbrecafe.modelo.Notificacion;

import java.util.List;

public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByPedido_IdOrderByIdDesc(Long pedidoId);
}