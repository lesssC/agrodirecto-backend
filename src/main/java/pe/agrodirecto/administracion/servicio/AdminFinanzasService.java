package pe.agrodirecto.administracion.servicio;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.administracion.dominio.AccionAdministrativa;
import pe.agrodirecto.administracion.dominio.TipoAccion;
import pe.agrodirecto.administracion.repositorio.AccionAdministrativaRepository;
import pe.agrodirecto.administracion.web.AdminPagoResponse;
import pe.agrodirecto.administracion.web.AdminPedidoResponse;
import pe.agrodirecto.administracion.web.PaginaResponse;
import pe.agrodirecto.compartido.error.NoEncontradoException;
import pe.agrodirecto.pagos.dominio.EstadoPago;
import pe.agrodirecto.pagos.dominio.Pago;
import pe.agrodirecto.pagos.repositorio.PagoRepository;
import pe.agrodirecto.pedidos.dominio.EstadoPedido;
import pe.agrodirecto.pedidos.dominio.Pedido;
import pe.agrodirecto.pedidos.repositorio.PedidoRepository;
import pe.agrodirecto.usuarios.dominio.Rol;
import pe.agrodirecto.usuarios.dominio.Usuario;
import pe.agrodirecto.usuarios.servicio.UsuarioActualService;

/** Listados de pedidos y pagos para la administración, y registro de la transferencia manual al agricultor. */
@Service
@RequiredArgsConstructor
public class AdminFinanzasService {

    private static final int TAMANO_MAXIMO = 100;

    private final PedidoRepository pedidos;
    private final PagoRepository pagos;
    private final AccionAdministrativaRepository auditoria;
    private final UsuarioActualService usuarioActual;
    private final Clock reloj;

    @Transactional(readOnly = true)
    public PaginaResponse<AdminPedidoResponse> pedidos(Jwt jwt, EstadoPedido estado, int pagina, int tamano) {
        usuarioActual.exigirRol(jwt, Rol.ADMINISTRADOR);
        Pageable paginacion = paginacion(pagina, tamano);
        Page<Pedido> resultado = estado == null ? pedidos.findAll(paginacion)
                : pedidos.findByEstado(estado, paginacion);
        return PaginaResponse.de(resultado, AdminPedidoResponse::de);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<AdminPagoResponse> pagos(Jwt jwt, EstadoPago estado, int pagina, int tamano) {
        usuarioActual.exigirRol(jwt, Rol.ADMINISTRADOR);
        Pageable paginacion = paginacion(pagina, tamano);
        Page<Pago> resultado = estado == null ? pagos.findAll(paginacion) : pagos.findByEstado(estado, paginacion);
        return PaginaResponse.de(resultado, AdminPagoResponse::de);
    }

    /** Solo si el pago está LIBERADO y aún no se marcó; deja constancia en la auditoría. */
    @Transactional
    public void marcarTransferido(Jwt jwt, Long id) {
        Usuario admin = usuarioActual.exigirRol(jwt, Rol.ADMINISTRADOR);
        Pago pago = pagos.findById(id).orElseThrow(() -> new NoEncontradoException("Pago", id));
        if (pago.getEstado() != EstadoPago.LIBERADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se marca como transferido un pago liberado.");
        }
        if (pago.getTransferidoEn() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este pago ya fue marcado como transferido.");
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        pago.setTransferidoEn(ahora);

        AccionAdministrativa accion = new AccionAdministrativa();
        accion.setAdministrador(admin);
        accion.setTipo(TipoAccion.MARCAR_PAGO_TRANSFERIDO);
        accion.setObjetivo("PAGO");
        accion.setObjetivoId(id);
        accion.setDetalle("Transferencia de S/ " + pago.getMontoProductor() + " al agricultor, hecha fuera del sistema");
        accion.setCreadoEn(ahora);
        auditoria.save(accion);
    }

    private static Pageable paginacion(int pagina, int tamano) {
        int numero = Math.max(pagina, 0);
        int cantidad = tamano < 1 ? 20 : Math.min(tamano, TAMANO_MAXIMO);
        return PageRequest.of(numero, cantidad, Sort.by(Sort.Direction.DESC, "id"));
    }
}