package co.uniajc.logistics.core.repository;

import co.uniajc.logistics.core.dominio.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación en memoria de {@link PedidoRepository}.
 *
 * <p>Usa un {@link ConcurrentHashMap} para soportar acceso concurrente básico
 * en escenarios de demostración. No es persistente: los datos se pierden al
 * detener la aplicación.</p>
 */
public class PedidoRepositoryEnMemoria implements PedidoRepository {

    private final Map<String, Pedido> almacen = new ConcurrentHashMap<>();

    @Override
    public Pedido guardar(Pedido pedido) {
        Objects.requireNonNull(pedido, "El pedido no puede ser nulo");
        almacen.put(pedido.getId(), pedido);
        return pedido;
    }

    @Override
    public Optional<Pedido> buscarPorId(String id) {
        return Optional.ofNullable(almacen.get(id));
    }

    @Override
    public List<Pedido> buscarTodos() {
        return new ArrayList<>(almacen.values());
    }
}
