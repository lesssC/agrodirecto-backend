package pe.agrodirecto.usuarios.servicio;

public interface CorreoService {

    void enviarRecuperacion(String destinatario, String nombre, String enlace);
}
