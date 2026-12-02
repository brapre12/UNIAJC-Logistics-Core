package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.estado.EnviadoEstado;
import co.uniajc.logistics.core.estado.EstadoPedido;

/**
 * Evento publicado cuando el pedido es despachado al cliente.
 */
public class EventoPedidoEnviado extends EventoPedido {

    public EventoPedidoEnviado(Pedido pedido, String estadoAnterior) {
        super(pedido, estadoAnterior, EnviadoEstado.NOMBRE);
    }

    @Override
    public Class<? extends EstadoPedido> getClaseEstadoNuevo() {
        return EnviadoEstado.class;
    }
}
