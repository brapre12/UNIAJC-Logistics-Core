package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.EnPreparacionEstado;
import co.uniajc.logistics.core.estado.EstadoPedido;

/**
 * Evento publicado cuando el pedido entra en preparación por la bodega.
 */
public class EventoPedidoEnPreparacion extends EventoPedido {

    public EventoPedidoEnPreparacion(Pedido pedido, String estadoAnterior) {
        super(pedido, estadoAnterior, EnPreparacionEstado.NOMBRE);
    }

    @Override
    public Class<? extends EstadoPedido> getClaseEstadoNuevo() {
        return EnPreparacionEstado.class;
    }
}
