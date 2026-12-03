package pe.agrodirecto.administracion.web;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** Respuesta paginada: {contenido, pagina, tamano, total}. */
public record PaginaResponse<T>(List<T> contenido, int pagina, int tamano, long total) {

    public static <E, T> PaginaResponse<T> de(Page<E> pagina, Function<E, T> conversor) {
        return new PaginaResponse<>(pagina.getContent().stream().map(conversor).toList(), pagina.getNumber(),
                pagina.getSize(), pagina.getTotalElements());
    }
}