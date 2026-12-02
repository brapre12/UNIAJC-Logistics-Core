package co.uniajc.logistics.core.comandos;

import co.uniajc.logistics.core.exception.ComandoException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Historial de comandos ejecutados.
 *
 * <p>Mantiene una pila (LIFO) de los comandos ejecutados para soportar la
 * operación de reversión ({@link #deshacerUltimo()}).</p>
 *
 * <p>Antes de permitir el {@code undo()} verifica que el pedido aún sea modificable
 * (no Enviado ni terminal), cumpliendo con la regla del proyecto:
 * "Una vez que el pedido se encuentre Enviado, no se permitirán nuevas operaciones de reversión".</p>
 *
 * <p>El historial es agnóstico al tipo concreto de comando (depende solo de la
 * interfaz {@link Comando}), por lo que nuevos comandos no requieren modificarlo (OCP).</p>
 */
public class HistorialComandos {

    private final Deque<Comando> pilaEjecutados;
    private final List<String> descripciones;

    public HistorialComandos() {
        this.pilaEjecutados = new ArrayDeque<>();
        this.descripciones = new ArrayList<>();
    }

    /**
     * Ejecuta el comando y lo apila en el historial.
     */
    public void ejecutar(Comando comando) {
        comando.execute();
        pilaEjecutados.push(comando);
        descripciones.add("EJECUTADO: " + comando.descripcion());
    }

    /**
     * Deshace el último comando ejecutado, si el pedido aún permite reversión.
     *
     * @throws ComandoException si el historial está vacío o el pedido ya fue enviado.
     */
    public void deshacerUltimo() {
        if (pilaEjecutados.isEmpty()) {
            throw new ComandoException("No hay comandos para deshacer.");
        }
        Comando ultimo = pilaEjecutados.peek();
        if (!ultimo.puedeDeshacer()) {
            throw new ComandoException("El pedido asociado al comando '"
                    + ultimo.descripcion() + "' ya no permite operaciones de reversión.");
        }
        try {
            ultimo.undo();
            pilaEjecutados.pop();
            descripciones.add("DESHECHO: " + ultimo.descripcion());
        } catch (ComandoException e) {
            // Si el undo falló por estado, propagamos la excepción y NO removemos el comando.
            descripciones.add("FALLO UNDO: " + ultimo.descripcion() + " — " + e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve la cantidad de comandos actualmente reversibles en la pila.
     */
    public int cantidadComandosEnPila() {
        return pilaEjecutados.size();
    }

    /**
     * Indica si existe al menos un comando ejecutado pendiente de deshacer.
     */
    public boolean hayComandosParaDeshacer() {
        return !pilaEjecutados.isEmpty();
    }

    /**
     * Devuelve la lista (inmutable) de descripciones de operaciones, en orden cronológico.
     */
    public List<String> getDescripciones() {
        return Collections.unmodifiableList(descripciones);
    }

    /**
     * Limpia la pila de comandos (no las descripciones históricas).
     * Útil cuando el pedido es enviado y las reversiones ya no tienen sentido.
     */
    public void bloquear() {
        pilaEjecutados.clear();
    }
}
