package pe.agrodirecto.administracion.web;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import pe.agrodirecto.pedidos.dominio.EstadoPedido;
import pe.agrodirecto.pedidos.dominio.Pedido;

/** Fila del listado de pedidos para la administración. */
public record AdminPedidoResponse(Long id, String codigo, EstadoPedido estado, String comprador, String productor,
        BigDecimal total, BigDecimal comision, BigDecimal montoProductor, LocalDateTime creadoEn,
        LocalDateTime actualizadoEn) {

    public static AdminPedidoResponse de(Pedido p) {
        return new AdminPedidoResponse(p.getId(), p.getCodigo(), p.getEstado(), p.getComprador().getNombre(),
                p.getProductor().getNombreComercial(), p.getTotal(), p.getComision(), p.getMontoProductor(),
                p.getCreadoEn(), p.getActualizadoEn());
    }
}