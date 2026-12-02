package co.uniajc.logistics.core.comandos;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.exception.ComandoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del patrón Command.
 *
 * <p>Verifican la ejecución y reversión de los comandos AplicarDescuento y
 * CambiarDireccion, la restricción de {@code undo()} tras envío, y la
 * integración con el historial.</p>
 */
class ComandosTest {

    @Test
    @DisplayName("AplicarDescuentoCommand: execute aplica el descuento correctamente")
    void aplicarDescuento_execute() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        BigDecimal totalAntes = pedido.getTotal();

        AplicarDescuentoCommand cmd = new AplicarDescuentoCommand(pedido, new BigDecimal("10"));
        cmd.execute();

        assertEquals(new BigDecimal("10"), pedido.getPorcentajeDescuento());
        assertTrue(pedido.getTotal().compareTo(totalAntes) < 0,
                "El total debe reducirse al aplicar un descuento");
    }

    @Test
    @DisplayName("AplicarDescuentoCommand: undo restaura el descuento anterior")
    void aplicarDescuento_undoRestauraDescuento() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        BigDecimal totalOriginal = pedido.getTotal();

        AplicarDescuentoCommand cmd = new AplicarDescuentoCommand(pedido, new BigDecimal("15"));
        cmd.execute();
        assertEquals(new BigDecimal("15"), pedido.getPorcentajeDescuento());

        cmd.undo();
        assertEquals(BigDecimal.ZERO, pedido.getPorcentajeDescuento(),
                "El undo debe restaurar el descuento a su valor anterior (0%)");
        assertEquals(totalOriginal, pedido.getTotal(),
                "Tras undo, el total debe coincidir con el original");
    }

    @Test
    @DisplayName("CambiarDireccionCommand: execute y undo funcionan correctamente")
    void cambiarDireccion_executeYUndo() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        Direccion original = pedido.getDireccionEnvio();
        Direccion nueva = new Direccion("Cra 100 #50-60", "Bogotá", "Colombia", "Sudamérica");

        CambiarDireccionCommand cmd = new CambiarDireccionCommand(pedido, nueva);
        cmd.execute();
        assertEquals(nueva, pedido.getDireccionEnvio(),
                "La dirección debe actualizarse a la nueva");

        cmd.undo();
        assertEquals(original, pedido.getDireccionEnvio(),
                "El undo debe restaurar la dirección original");
    }

    @Test
    @DisplayName("Restricción undo: no se puede deshacer tras Enviado")
    void noSePuedeDeshacerTrasEnviado() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        AplicarDescuentoCommand cmd = new AplicarDescuentoCommand(pedido, new BigDecimal("10"));
        cmd.execute();

        // Avanzamos el pedido hasta Enviado
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        ComandoException ex = assertThrows(ComandoException.class, cmd::undo,
                "El undo debe fallar tras enviar el pedido");
        assertTrue(ex.getMessage().contains("Enviado"));
    }

    @Test
    @DisplayName("Restricción execute: no se puede ejecutar un comando sobre pedido Enviado")
    void noSePuedeEjecutarComandoSobrePedidoEnviado() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(ComandoException.class,
                () -> new AplicarDescuentoCommand(pedido, new BigDecimal("5")).execute());
        assertThrows(ComandoException.class,
                () -> new CambiarDireccionCommand(pedido,
                        new Direccion("X", "Y", "Z", "Sudamérica")).execute());
    }

    @Test
    @DisplayName("puedeDeshacer devuelve false cuando el pedido fue enviado")
    void puedeDeshacer_falseTrasEnvio() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        Comando cmd = new AplicarDescuentoCommand(pedido, new BigDecimal("5"));
        assertTrue(cmd.puedeDeshacer());

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertFalse(cmd.puedeDeshacer(),
                "No se puede deshacer cuando el pedido fue enviado");
    }

    @Test
    @DisplayName("HistorialComandos registra y deshace en orden LIFO")
    void historial_deshaceEnOrdenLIFO() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10")));
        historial.ejecutar(new CambiarDireccionCommand(pedido,
                new Direccion("Cra 1", "Cali", "Colombia", "Sudamérica")));

        assertEquals(2, historial.cantidadComandosEnPila());
        assertEquals(2, historial.getDescripciones().size());

        historial.deshacerUltimo();
        assertEquals(1, historial.cantidadComandosEnPila(),
                "Tras deshacer uno, debe quedar 1 comando en la pila");

        historial.deshacerUltimo();
        assertEquals(0, historial.cantidadComandosEnPila());
    }

    @Test
    @DisplayName("HistorialComandos lanza excepción controlada al deshacer con pila vacía")
    void historial_lanzaExcepcionSiPilaVacia() {
        HistorialComandos historial = new HistorialComandos();
        assertThrows(ComandoException.class, historial::deshacerUltimo);
    }
}
