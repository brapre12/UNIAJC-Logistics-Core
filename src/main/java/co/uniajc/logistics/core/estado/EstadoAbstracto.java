package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;
import co.uniajc.logistics.core.exception.TransicionEstadoException;
import co.uniajc.logistics.core.exception.ComandoException;

/**
 * Estado abstracto base que implementa {@link EstadoPedido} rechazando por defecto
 * todas las transiciones.
 *
 * <p>Las subclases concretas sobrescriben únicamente los métodos que representan
 * transiciones válidas desde su estado. Esto evita duplicación de código y
 * centraliza el comportamiento "transición inválida".</p>
 *
 * <p>Aplica el patrón Template Method implícito: el método default lanza la
 * excepción, y cada subclase redefine solo lo permitido.</p>
 */
public abstract class EstadoAbstracto implements EstadoPedido {

    protected TransicionEstadoException transicionInvalida(Pedido pedido, String operacion) {
        return new TransicionEstadoException(getNombre(), operacion);
    }

    @Override
    public void pagar(Pedido pedido) {
        throw transicionInvalida(pedido, "pagar");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw transicionInvalida(pedido, "preparar");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw transicionInvalida(pedido, "enviar");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw transicionInvalida(pedido, "entregar");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw transicionInvalida(pedido, "cancelar");
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio estrategia) {
        throw transicionInvalida(pedido, "cambiar estrategia de envío");
    }

    @Override
    public boolean permiteComandosAdministrativos() {
        return false;
    }

    @Override
    public void validarComandoAdministrativo(Pedido pedido) {
        throw new ComandoException("El pedido " + pedido.getId()
                + " se encuentra en estado '" + getNombre()
                + "'. No se permiten operaciones administrativas.");
    }
}
