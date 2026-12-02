package co.uniajc.logistics.core.eventos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Observador de auditoría.
 *
 * <p>Registra cada transición exitosa de estado con su timestamp, estado anterior
 * y estado nuevo. Mantiene un historial de auditoría consultable.</p>
 *
 * <p>Se suscribe a {@link EventoPedido} (clase base) para registrar absolutamente
 * todas las transiciones, sin filtrar tipos.</p>
 */
public class AuditoriaLogger implements Observador<EventoPedido> {

    private final List<RegistroAuditoria> historial;

    public AuditoriaLogger() {
        this.historial = new ArrayList<>();
    }

    @Override
    public void manejar(EventoPedido evento) {
        historial.add(new RegistroAuditoria(
                evento.getPedido().getId(),
                evento.getEstadoAnterior(),
                evento.getEstadoNuevo(),
                evento.getTimestamp()
        ));
    }

    public List<RegistroAuditoria> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    /**
     * Registro individual de auditoría. Inmutable.
     */
    public static final class RegistroAuditoria {

        private final String pedidoId;
        private final String estadoAnterior;
        private final String estadoNuevo;
        private final LocalDateTime timestamp;

        public RegistroAuditoria(String pedidoId, String estadoAnterior,
                                  String estadoNuevo, LocalDateTime timestamp) {
            this.pedidoId = Objects.requireNonNull(pedidoId);
            this.estadoAnterior = estadoAnterior;
            this.estadoNuevo = Objects.requireNonNull(estadoNuevo);
            this.timestamp = Objects.requireNonNull(timestamp);
        }

        public String getPedidoId() {
            return pedidoId;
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

        @Override
        public String toString() {
            return String.format("[%s] Pedido %s: %s → %s",
                    timestamp, pedidoId, estadoAnterior, estadoNuevo);
        }
    }
}
