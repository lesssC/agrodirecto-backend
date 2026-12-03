package pe.agrodirecto.administracion.web;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.administracion.servicio.AdminFinanzasService;
import pe.agrodirecto.pagos.dominio.EstadoPago;
import pe.agrodirecto.pedidos.dominio.EstadoPedido;

/** Pedidos y pagos vistos por la administración. Spring Security ya exige el rol ADMINISTRADOR en /api/admin/**. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminFinanzasController {

    private final AdminFinanzasService servicio;

    @GetMapping("/pedidos")
    public PaginaResponse<AdminPedidoResponse> pedidos(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) EstadoPedido estado, @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        return servicio.pedidos(jwt, estado, pagina, tamano);
    }

    @GetMapping("/pagos")
    public PaginaResponse<AdminPagoResponse> pagos(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) EstadoPago estado, @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        return servicio.pagos(jwt, estado, pagina, tamano);
    }

    @PostMapping("/pagos/{id}/marcar-transferido")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarTransferido(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.marcarTransferido(jwt, id);
    }
}