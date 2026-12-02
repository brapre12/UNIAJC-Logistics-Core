package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;

/**
 * Estado en el que la bodega está alistando los productos del pedido.
 *
 * <p>Transiciones válidas desde aquí:</p>
 * <ul>
 *   <li>{@code enviar()} → {@link EnviadoEstado}</li>
 *   <li>{@code cancelar()} → {@link CanceladoEstado}</li>
 * </ul>
 */
public class EnPreparacionEstado extends EstadoAbstracto {

    public static final String NOMBRE = "EnPreparacion";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void enviar(Pedido pedido) {
        pedido.setEstado(new EnviadoEstado());
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.setEstado(new CanceladoEstado());
    }
    @Override
    public boolean permiteComandosAdministrativos() {
        return true;
    }
    @Override
    public void validarComandoAdministrativo(Pedido pedido) {
        // Este estado permite ejecutar y deshacer comandos administrativos.
    }
}
