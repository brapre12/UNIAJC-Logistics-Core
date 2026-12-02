package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.EntregadoEstado;
import co.uniajc.logistics.core.estado.EstadoPedido;

/**
 * Evento publicado cuando el pedido es entregado al cliente (estado terminal).
 */
public class EventoPedidoEntregado extends EventoPedido {

    public EventoPedidoEntregado(Pedido pedido, String estadoAnterior) {
        super(pedido, estadoAnterior, EntregadoEstado.NOMBRE);
    }

    @Override
    public Class<? extends EstadoPedido> getClaseEstadoNuevo() {
        return EntregadoEstado.class;
    }
}
