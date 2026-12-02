package co.uniajc.logistics.core.comandos;

/**
 * Interfaz del patrón Command para operaciones administrativas reversibles.
 *
 * <p>Cada comando concreto:</p>
 * <ul>
 *   <li>Implementa {@link #execute()} para aplicar la operación.</li>
 *   <li>Implementa {@link #undo()} para revertir la operación.</li>
 *   <li>Implementa {@link #puedeDeshacer()} para indicar si, dado el estado
 *       actual del pedido asociado, el comando aún puede deshacerse.</li>
 * </ul>
 *
 * <p>Cada comando conoce internamente el pedido sobre el que opera, por lo que
 * no requiere que se le pase como parámetro en {@code puedeDeshacer()}.</p>
 *
 * <p>El principio Abierto/Cerrado se cumple: nuevos comandos pueden agregarse
 * implementando esta interfaz, sin modificar el {@link HistorialComandos}
 * ni los comandos existentes.</p>
 */
public interface Comando {

    /**
     * Ejecuta la operación sobre el pedido.
     *
     * @throws co.uniajc.logistics.core.exception.ComandoException si la operación no puede ejecutarse.
     */
    void execute();

    /**
     * Revierte la operación realizada por {@link #execute()}.
     *
     * @throws co.uniajc.logistics.core.exception.ComandoException si la operación no puede deshacerse
     *         (por ejemplo, el pedido ya fue enviado).
     */
    void undo();

    /**
     * Indica si el comando puede deshacerse dado el estado actual del pedido asociado.
     *
     * <p>La restricción del proyecto es: no se permiten reversiones una vez
     * el pedido esté Enviado o en estados terminales.</p>
     */
    boolean puedeDeshacer();

    /**
     * Descripción legible del comando (para historial y UI).
     */
    String descripcion();
}
