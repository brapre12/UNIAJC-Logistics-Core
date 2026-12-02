package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.dominio.Pedido;

/**
 * Interfaz base del patrón Chain of Responsibility para validación de pedidos.
 *
 * <p>Cada validador concreto implementa una única responsabilidad de validación.
 * La cadena se construye enlazando validadores mediante {@link #setSiguiente(Validador)}
 * y se procesa secuencialmente con {@link #validar(Pedido, ResultadoValidacion)}.</p>
 *
 * <p>El principio Abierto/Cerrado se cumple: nuevos validadores pueden agregarse
 * implementando esta interfaz, sin modificar la cadena ni los demás validadores.</p>
 */
public interface Validador {

    /**
     * Establece el siguiente validador en la cadena.
     *
     * @return el validador pasado como argumento, para permitir encadenamiento fluido.
     */
    Validador setSiguiente(Validador siguiente);

    /**
     * Obtiene el siguiente validador en la cadena.
     */
    Validador getSiguiente();

    /**
     * Nombre legible del validador (para logging y mensajes de error).
     */
    String getNombre();

    /**
     * Procesa el pedido: si la validación propia es exitosa, invoca al siguiente
     * validador; si falla, detiene la cadena y registra el motivo.
     *
     * <p>Este método es {@code default} para centralizar el manejo de la cadena
     * y evitar duplicación en cada implementación concreta (Template Method).</p>
     */
    default ResultadoValidacion validar(Pedido pedido, ResultadoValidacion resultadoParcial) {
        if (!resultadoParcial.isValido()) {
            // Alguien antes en la cadena ya rechazó: detener.
            return resultadoParcial;
        }
        ResultadoValidacion miResultado = ejecutar(pedido);
        if (!miResultado.isValido()) {
            return miResultado;
        }
        if (getSiguiente() == null) {
            return ResultadoValidacion.ok();
        }
        return getSiguiente().validar(pedido, miResultado);
    }

    /**
     * Lógica específica de cada validador concreto.
     */
    ResultadoValidacion ejecutar(Pedido pedido);
}
