package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.EstadoPedido;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Evento base del sistema de notificaciones (patrón Observer).
 *
 * <p>Cada transición exitosa de estado genera un evento específico que hereda
 * de esta clase. Los observadores se suscriben al tipo concreto de evento que
 * les interesa, evitando condicionales internos para filtrar estados.</p>
 *
 * <p>El campo {@code estadoAnterior} y {@code estadoNuevo} permiten a los
 * observadores registrar auditoría y mensajes sin tener que inspeccionar el
 * pedido completo.</p>
 */
public abstract class EventoPedido {

    private final Pedido pedido;
    private final String estadoAnterior;
    private final String estadoNuevo;
    private final LocalDateTime timestamp;

    protected EventoPedido(Pedido pedido, String estadoAnterior, String estadoNuevo) {
        this.pedido = Objects.requireNonNull(pedido, "El pedido no puede ser nulo");
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = Objects.requireNonNull(estadoNuevo, "El estado nuevo es obligatorio");
        this.timestamp = LocalDateTime.now();
    }

    public Pedido getPedido() {
        return pedido;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Devuelve la clase de estado concreto asociada a este evento.
     * Útil para los observadores tipados.
     */
    public abstract Class<? extends EstadoPedido> getClaseEstadoNuevo();
}
