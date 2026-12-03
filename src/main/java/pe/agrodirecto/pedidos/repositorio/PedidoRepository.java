package pe.agrodirecto.pedidos.repositorio;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import pe.agrodirecto.pedidos.dominio.EstadoPedido;
import pe.agrodirecto.pedidos.dominio.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
        Page<Pedido> findByEstado(EstadoPedido estado, Pageable pageable);
    List<Pedido> findByCompradorIdOrderByCreadoEnDesc(Long compradorId);

    List<Pedido> findByProductorIdInOrderByCreadoEnDesc(Collection<Long> productorIds);

    long countByCompradorIdAndEstado(Long compradorId, EstadoPedido estado);

    long countByProductorIdAndEstado(Long productorId, EstadoPedido estado);

    long countByCompradorIdAndEstadoIn(Long compradorId, Collection<EstadoPedido> estados);

    Optional<Pedido> findByCodigo(String codigo);

    List<Pedido> findByProductorIdInAndEstadoOrderByCreadoEn(Collection<Long> productorIds, EstadoPedido estado);

    /** Entregados hace tiempo sin confirmación ni reclamo: su pago se libera solo (RN-C2). */
    List<Pedido> findByEstadoAndEntregadoEnBefore(EstadoPedido estado, LocalDateTime limite);

    /** Pedidos pagados que aún esperan la respuesta del productor. */
    List<Pedido> findByEstadoAndActualizadoEnBefore(EstadoPedido estado, LocalDateTime limite);

    /** Registrados que nunca se pagaron: se cancelan para liberar el stock. */
    List<Pedido> findByEstadoAndCreadoEnBefore(EstadoPedido estado, LocalDateTime limite);

}
