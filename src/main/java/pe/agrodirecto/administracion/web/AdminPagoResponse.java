package pe.agrodirecto.administracion.web;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import pe.agrodirecto.pagos.dominio.EstadoPago;
import pe.agrodirecto.pagos.dominio.MetodoPago;
import pe.agrodirecto.pagos.dominio.Pago;

/** Fila del listado de pagos para la administración. */
public record AdminPagoResponse(Long id, Long pedidoId, EstadoPago estado, BigDecimal monto, MetodoPago metodo,
        String referencia, BigDecimal montoProductor, BigDecimal comision, LocalDateTime pagadoEn,
        LocalDateTime liberadoEn, LocalDateTime devueltoEn, LocalDateTime transferidoEn) {

    public static AdminPagoResponse de(Pago p) {
        return new AdminPagoResponse(p.getId(), p.getPedidoId(), p.getEstado(), p.getMonto(), p.getMetodo(),
                p.getReferencia(), p.getMontoProductor(), p.getComision(), p.getPagadoEn(), p.getLiberadoEn(),
                p.getDevueltoEn(), p.getTransferidoEn());
    }
}