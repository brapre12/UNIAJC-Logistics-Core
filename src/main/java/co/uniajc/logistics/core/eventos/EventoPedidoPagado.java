package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.EstadoPedido;
import co.uniajc.logistics.core.estado.PagadoEstado;

/**
 * Evento publicado cuando un pedido ha sido pagado exitosamente.
 *
 * <p>Es el único evento al que se suscribe {@code BodegaListener} para generar
 * la orden de alistamiento, evitando cualquier condicional sobre el estado.</p>
 */
public class EventoPedidoPagado extends EventoPedido {

    public EventoPedidoPagado(Pedido pedido, String estadoAnterior) {
        super(pedido, estadoAnterior, PagadoEstado.NOMBRE);
    }

    @Override
    public Class<? extends EstadoPedido> getClaseEstadoNuevo() {
        return PagadoEstado.class;
    }
}
