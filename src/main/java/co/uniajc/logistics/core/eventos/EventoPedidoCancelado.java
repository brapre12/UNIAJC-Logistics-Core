package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.CanceladoEstado;
import co.uniajc.logistics.core.estado.EstadoPedido;

/**
 * Evento publicado cuando el pedido es cancelado.
 */
public class EventoPedidoCancelado extends EventoPedido {

    public EventoPedidoCancelado(Pedido pedido, String estadoAnterior) {
        super(pedido, estadoAnterior, CanceladoEstado.NOMBRE);
    }

    @Override
    public Class<? extends EstadoPedido> getClaseEstadoNuevo() {
        return CanceladoEstado.class;
    }
}
