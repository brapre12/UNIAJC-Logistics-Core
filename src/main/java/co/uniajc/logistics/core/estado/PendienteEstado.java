package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;

/**
 * Estado inicial: el pedido fue creado pero aún no ha sido pagado.
 *
 * <p>Transiciones válidas desde aquí:</p>
 * <ul>
 *   <li>{@code pagar()} → {@link PagadoEstado}</li>
 *   <li>{@code cancelar()} → {@link CanceladoEstado}</li>
 * </ul>
 */
public class PendienteEstado extends EstadoAbstracto {

    public static final String NOMBRE = "Pendiente";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void pagar(Pedido pedido) {
        pedido.setEstado(new PagadoEstado());
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.setEstado(new CanceladoEstado());
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio estrategia) {
        pedido.setEstrategiaEnvio(estrategia);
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
