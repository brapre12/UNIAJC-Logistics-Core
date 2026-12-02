package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.exception.EstadoTerminalException;
import co.uniajc.logistics.core.exception.TransicionEstadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del patrón State: ciclo de vida del pedido.
 *
 * <p>Verifican las transiciones válidas, las inválidas, el bloqueo de cancelación
 * tras envío y la naturaleza terminal de los estados Entregado y Cancelado.</p>
 */
class EstadoPedidoTest {

    @Test
    @DisplayName("4. Transición inválida: no se puede preparar un pedido Pendiente (debe pagarse primero)")
    void noSePuedePrepararDesdePendiente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        assertEquals(PendienteEstado.NOMBRE, pedido.getEstado().getNombre());

        TransicionEstadoException ex = assertThrows(
                TransicionEstadoException.class,
                pedido::preparar,
                "Preparar desde Pendiente debe lanzar excepción"
        );
        assertEquals(PendienteEstado.NOMBRE, ex.getEstadoActual());
        assertTrue(ex.getMessage().contains("preparar"));
    }

    @Test
    @DisplayName("Transición válida: Pendiente → Pagado → EnPreparacion")
    void flujoPendientePagadoPreparacion() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        assertEquals(PagadoEstado.NOMBRE, pedido.getEstado().getNombre());
        pedido.preparar();
        assertEquals(EnPreparacionEstado.NOMBRE, pedido.getEstado().getNombre());
    }

    @Test
    @DisplayName("5. No se puede cancelar un pedido Enviado (lanza excepción controlada)")
    void noSePuedeCancelarPedidoEnviado() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        assertEquals(EnviadoEstado.NOMBRE, pedido.getEstado().getNombre());

        TransicionEstadoException ex = assertThrows(
                TransicionEstadoException.class,
                pedido::cancelar,
                "Cancelar un pedido Enviado debe lanzar excepción controlada"
        );
        assertEquals(EnviadoEstado.NOMBRE, ex.getEstadoActual());
    }

    @Test
    @DisplayName("Cancelación válida desde Pendiente")
    void cancelarDesdePendiente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.cancelar();
        assertEquals(CanceladoEstado.NOMBRE, pedido.getEstado().getNombre());
    }

    @Test
    @DisplayName("Cancelación válida desde Pagado")
    void cancelarDesdePagado() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        pedido.cancelar();
        assertEquals(CanceladoEstado.NOMBRE, pedido.getEstado().getNombre());
    }

    @Test
    @DisplayName("Cancelación válida desde EnPreparacion")
    void cancelarDesdeEnPreparacion() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        pedido.preparar();
        pedido.cancelar();
        assertEquals(CanceladoEstado.NOMBRE, pedido.getEstado().getNombre());
    }

    @Test
    @DisplayName("Estado Entregado es terminal: no permite ninguna transición")
    void estadoEntregadoEsTerminal() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();
        assertEquals(EntregadoEstado.NOMBRE, pedido.getEstado().getNombre());

        assertThrows(EstadoTerminalException.class, pedido::pagar);
        assertThrows(EstadoTerminalException.class, pedido::preparar);
        assertThrows(EstadoTerminalException.class, pedido::enviar);
        assertThrows(EstadoTerminalException.class, pedido::entregar);
        assertThrows(EstadoTerminalException.class, pedido::cancelar);
    }

    @Test
    @DisplayName("Estado Cancelado es terminal: no permite ninguna transición")
    void estadoCanceladoEsTerminal() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.cancelar();
        assertEquals(CanceladoEstado.NOMBRE, pedido.getEstado().getNombre());

        assertThrows(EstadoTerminalException.class, pedido::pagar);
        assertThrows(EstadoTerminalException.class, pedido::preparar);
        assertThrows(EstadoTerminalException.class, pedido::enviar);
        assertThrows(EstadoTerminalException.class, pedido::entregar);
    }

    @Test
    @DisplayName("No se puede entregar un pedido que no haya sido enviado")
    void noSePuedeEntregarDesdePagado() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        assertThrows(TransicionEstadoException.class, pedido::entregar);
    }

    @Test
    @DisplayName("Catálogo de estados devuelve los 6 estados conocidos")
    void catalogoExponeTodosLosEstados() {
        assertEquals(6, CatalogoEstados.nombres().size());
        assertNotNull(CatalogoEstados.porNombre(PendienteEstado.NOMBRE));
        assertNotNull(CatalogoEstados.porNombre(PagadoEstado.NOMBRE));
        assertNotNull(CatalogoEstados.porNombre(EnPreparacionEstado.NOMBRE));
        assertNotNull(CatalogoEstados.porNombre(EnviadoEstado.NOMBRE));
        assertNotNull(CatalogoEstados.porNombre(EntregadoEstado.NOMBRE));
        assertNotNull(CatalogoEstados.porNombre(CanceladoEstado.NOMBRE));
    }
}
