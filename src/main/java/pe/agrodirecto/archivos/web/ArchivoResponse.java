package pe.agrodirecto.archivos.web;

public record ArchivoResponse(
        String url,
        String nombreOriginal,
        String tipoContenido,
        long tamanio) {
}