package co.uniajc.logistics.core.eventos;

/**
 * Interfaz funcional del patrón Observer.
 *
 * <p>Cada observador concreto se suscribe a un tipo específico de evento
 * mediante {@link PublicadorEventos#suscribir(Class, Observador)}, evitando
 * condicionales internos para decidir qué eventos procesar.</p>
 *
 * @param <T> tipo concreto de evento que este observador sabe manejar.
 */
@FunctionalInterface
public interface Observador<T extends EventoPedido> {

    /**
     * Método invocado por el publicador cuando ocurre un evento del tipo suscrito.
     */
    void manejar(T evento);
}
