package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;

/**
 * Estado en el que el pago ha sido confirmado. La bodega puede iniciar el alistamiento.
 *
 * <p>Transiciones válidas desde aquí:</p>
 * <ul>
 *   <li>{@code preparar()} → {@link EnPreparacionEstado}</li>
 *   <li>{@code cancelar()} → {@link CanceladoEstado}</li>
 * </ul>
 */
public class PagadoEstado extends EstadoAbstracto {

    public static final String NOMBRE = "Pagado";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void preparar(Pedido pedido) {
        pedido.setEstado(new EnPreparacionEstado());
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
