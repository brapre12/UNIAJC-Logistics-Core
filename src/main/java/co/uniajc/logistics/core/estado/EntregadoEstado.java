package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.exception.EstadoTerminalException;

/**
 * Estado terminal: el pedido fue entregado al cliente.
 *
 * <p>Desde este estado no se permite ninguna transición ni modificación.
 * Cualquier intento lanza {@link EstadoTerminalException} controlada.</p>
 */
public class EntregadoEstado extends EstadoAbstracto {

    public static final String NOMBRE = "Entregado";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoTerminalException(NOMBRE, "pagar");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoTerminalException(NOMBRE, "preparar");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoTerminalException(NOMBRE, "enviar");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new EstadoTerminalException(NOMBRE, "entregar");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new EstadoTerminalException(NOMBRE, "cancelar");
    }
}
