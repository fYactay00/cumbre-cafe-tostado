package pe.edu.utp.cumbrecafe.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.cumbrecafe.modelo.OpcionBebida;
import pe.edu.utp.cumbrecafe.modelo.TipoOpcionBebida;

import java.util.List;

public interface OpcionBebidaRepositorio extends JpaRepository<OpcionBebida, Long> {

    List<OpcionBebida> findByTipoOrderByRecargoAscNombreAsc(TipoOpcionBebida tipo);
}