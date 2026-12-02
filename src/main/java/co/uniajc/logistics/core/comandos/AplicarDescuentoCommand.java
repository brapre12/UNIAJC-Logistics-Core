package co.uniajc.logistics.core.comandos;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.exception.ComandoException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Comando que aplica un porcentaje de descuento al pedido.
 *
 * <p>Conserva el porcentaje anterior para poder revertir la operación en {@link #undo()}.</p>
 *
 * <p>No se puede ejecutar (ni deshacer) si el pedido ya fue enviado, entregado o cancelado:
 * el control de estado lo centraliza el método {@link #verificarPedidoModificable(Pedido)}.</p>
 */
public class AplicarDescuentoCommand implements Comando {

    private final Pedido pedido;
    private final BigDecimal porcentajeNuevo;
    private BigDecimal porcentajeAnterior;
    private boolean ejecutado;

    public AplicarDescuentoCommand(Pedido pedido, BigDecimal porcentajeNuevo) {
        this.pedido = Objects.requireNonNull(pedido, "El pedido no puede ser nulo");
        this.porcentajeNuevo = Objects.requireNonNull(porcentajeNuevo, "El porcentaje no puede ser nulo");
        if (porcentajeNuevo.signum() < 0 || porcentajeNuevo.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100");
        }
    }

    @Override
    public void execute() {
        verificarPedidoModificable(pedido);
        this.porcentajeAnterior = pedido.getPorcentajeDescuento();
        pedido.setPorcentajeDescuento(porcentajeNuevo);
        this.ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new ComandoException("No se puede deshacer un comando que no fue ejecutado.");
        }
        verificarPedidoModificable(pedido);
        pedido.setPorcentajeDescuento(porcentajeAnterior);
        this.ejecutado = false;
    }

    @Override
    public boolean puedeDeshacer() {
        return esPedidoModificable(pedido);
    }

    @Override
    public String descripcion() {
        return String.format("AplicarDescuento(pedido=%s, %.2f%%)", pedido.getId(), porcentajeNuevo);
    }

    /**
     * Verifica que el pedido se encuentre en un estado modificable
     * (es decir, NO Enviado, NO Entregado, NO Cancelado).
     *
     * @throws ComandoException si el estado no permite la modificación.
     */
    static void verificarPedidoModificable(Pedido pedido) {
        pedido.getEstado().validarComandoAdministrativo(pedido);
    }

    /**
     * Devuelve {@code true} si el pedido puede ser modificado por comandos administrativos.
     */
    static boolean esPedidoModificable(Pedido pedido) {
        return pedido.getEstado().permiteComandosAdministrativos();
    }
}
