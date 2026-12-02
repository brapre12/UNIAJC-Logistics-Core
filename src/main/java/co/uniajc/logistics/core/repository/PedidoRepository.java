package co.uniajc.logistics.core.repository;

import co.uniajc.logistics.core.dominio.Pedido;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de pedidos.
 *
 * <p>Define el contrato de persistencia del agregado {@link Pedido}.
 * La implementación concreta puede ser en memoria, relacional, NoSQL, etc.,
 * sin afectar al dominio (principio de Inversión de Dependencias).</p>
 *
 * <p>En el prototipo se entrega una implementación en memoria
 * {@link PedidoRepositoryEnMemoria}; en un entorno real se sustituiría por
 * una implementación JPA/MongoDB/etc.</p>
 */
public interface PedidoRepository {

    /**
     * Persiste (o actualiza) el pedido.
     */
    Pedido guardar(Pedido pedido);

    /**
     * Busca un pedido por su id.
     */
    Optional<Pedido> buscarPorId(String id);

    /**
     * Devuelve todos los pedidos registrados.
     */
    List<Pedido> buscarTodos();
}
