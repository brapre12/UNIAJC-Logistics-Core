package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;

/**
 * Estado en el que el pedido ha sido despachado y está en camino al cliente.
 *
 * <p>Transiciones válidas desde aquí:</p>
 * <ul>
 *   <li>{@code entregar()} → {@link EntregadoEstado}</li>
 * </ul>
 *
 * <p>La cancelación está explícitamente prohibida: si se intenta, la clase base
 * lanzará {@link co.uniajc.logistics.core.exception.TransicionEstadoException}
 * con el detalle correspondiente, conforme a las reglas del negocio.</p>
 */
public class EnviadoEstado extends EstadoAbstracto {

    public static final String NOMBRE = "Enviado";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.setEstado(new EntregadoEstado());
    }
}
