package co.uniajc.logistics.core.eventos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observador especializado del patrón Observer.
 *
 * <p>Se suscribe EXCLUSIVAMENTE a {@link EventoPedidoPagado} — jamás se le
 * notifican otros tipos de eventos. De este modo evita condicionales internos
 * para detectar el estado "Pagado", cumpliendo estrictamente con el requisito
 * del proyecto.</p>
 *
 * <p>Cuando se dispara el evento, genera una orden de alistamiento para la
 * bodega y la almacena en una lista interna consultable.</p>
 */
public class BodegaListener implements Observador<EventoPedidoPagado> {

    private final List<String> ordenesAlistamiento;

    public BodegaListener() {
        this.ordenesAlistamiento = new ArrayList<>();
    }

    @Override
    public void manejar(EventoPedidoPagado evento) {
        // Como el observador está suscrito únicamente a EventoPedidoPagado,
        // no se requiere ningún if/switch para verificar el estado.
        String orden = String.format(
                "[ORDEN DE ALISTAMIENTO] Pedido %s | Cliente: %s | Productos: %d | Dirección: %s",
                evento.getPedido().getId(),
                evento.getPedido().getCliente().getNombre(),
                evento.getPedido().getLineas().size(),
                evento.getPedido().getDireccionEnvio()
        );
        ordenesAlistamiento.add(orden);
    }

    public List<String> getOrdenesAlistamiento() {
        return Collections.unmodifiableList(ordenesAlistamiento);
    }
}
