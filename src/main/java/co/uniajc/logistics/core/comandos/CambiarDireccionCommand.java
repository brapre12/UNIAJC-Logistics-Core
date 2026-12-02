package co.uniajc.logistics.core.comandos;

import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.exception.ComandoException;

import java.util.Objects;

/**
 * Comando que cambia la dirección de envío de un pedido.
 *
 * <p>Conserva la dirección anterior para poder revertir la operación en {@link #undo()}.</p>
 *
 * <p>Sigue la misma restricción de estado que {@link AplicarDescuentoCommand}.</p>
 */
public class CambiarDireccionCommand implements Comando {

    private final Pedido pedido;
    private final Direccion direccionNueva;
    private Direccion direccionAnterior;
    private boolean ejecutado;

    public CambiarDireccionCommand(Pedido pedido, Direccion direccionNueva) {
        this.pedido = Objects.requireNonNull(pedido, "El pedido no puede ser nulo");
        this.direccionNueva = Objects.requireNonNull(direccionNueva, "La dirección no puede ser nula");
    }

    @Override
    public void execute() {
        AplicarDescuentoCommand.verificarPedidoModificable(pedido);
        this.direccionAnterior = pedido.getDireccionEnvio();
        pedido.setDireccionEnvio(direccionNueva);
        this.ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new ComandoException("No se puede deshacer un comando que no fue ejecutado.");
        }
        AplicarDescuentoCommand.verificarPedidoModificable(pedido);
        pedido.setDireccionEnvio(direccionAnterior);
        this.ejecutado = false;
    }

    @Override
    public boolean puedeDeshacer() {
        return AplicarDescuentoCommand.esPedidoModificable(pedido);
    }

    @Override
    public String descripcion() {
        return String.format("CambiarDireccion(pedido=%s, nueva=%s)", pedido.getId(), direccionNueva);
    }
}
