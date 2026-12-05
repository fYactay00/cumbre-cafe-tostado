package pe.edu.utp.cumbrecafe.servicio;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import pe.edu.utp.cumbrecafe.modelo.Categoria;
import pe.edu.utp.cumbrecafe.repositorio.CategoriaRepositorio;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaServicio {

    private final CategoriaRepositorio repositorio;

    public CategoriaServicio(CategoriaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Categoria> listar() {
        return repositorio.findAllByOrderByNombreAsc();
    }

    public Optional<Categoria> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public void registrar(String nombre) {
        guardar(new Categoria(validarNombre(nombre)));
    }

    public void editar(Categoria categoria, String nombre) {
        categoria.cambiarNombre(validarNombre(nombre));
        guardar(categoria);
    }

    public void cambiarDisponibilidad(Categoria categoria, boolean disponible) {
        categoria.cambiarDisponibilidad(disponible);
        repositorio.save(categoria);
    }

    public void eliminar(Categoria categoria) {
        repositorio.delete(categoria);
    }

    private String validarNombre(String nombre) {
        String nombreLimpio = nombre.strip();

        if (nombreLimpio.isEmpty() || nombreLimpio.length() > 80) {
            throw new IllegalArgumentException("Escribe un nombre de entre 1 y 80 caracteres.");
        }

        return nombreLimpio;
    }

    private void guardar(Categoria categoria) {
        try {
            repositorio.save(categoria);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre.", ex);
        }
    }
}