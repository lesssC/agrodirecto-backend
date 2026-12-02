package pe.agrodirecto.catalogo.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.catalogo.dominio.Categoria;
import pe.agrodirecto.catalogo.repositorio.CategoriaRepository;
import pe.agrodirecto.catalogo.repositorio.ProductoRepository;
import pe.agrodirecto.catalogo.web.CategoriaRequest;
import pe.agrodirecto.catalogo.web.CategoriaResponse;
import pe.agrodirecto.compartido.error.NoEncontradoException;
import pe.agrodirecto.compartido.error.ReglaNegocioException;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findAllByOrderByNombre().stream().map(CategoriaResponse::de).toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest solicitud) {
        String nombre = solicitud.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException(null, "Ya existe una categoria con ese nombre.");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return CategoriaResponse.de(categorias.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest solicitud) {
        Categoria categoria = buscar(id);
        String nombre = solicitud.nombre().trim();
        if (categorias.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException(null, "Ya existe otra categoria con ese nombre.");
        }
        categoria.setNombre(nombre);
        return CategoriaResponse.de(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw new ReglaNegocioException(null, "No se puede eliminar una categoria que tiene productos.");
        }
        categorias.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new NoEncontradoException("Categoria", id));
    }
}
