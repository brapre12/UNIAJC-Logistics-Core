package co.uniajc.logistics.core.validacion;

/**
 * Clase base abstracta que implementa el manejo del puntero "siguiente"
 * compartido por todos los validadores concretos.
 *
 * <p>Centraliza la gestión del enlace de la cadena (DRY). Los validadores
 * concretos solo implementan {@link #ejecutar(co.uniajc.logistics.core.dominio.Pedido)}
 * y {@link #getNombre()}.</p>
 */
public abstract class ValidadorAbstracto implements Validador {

    private Validador siguiente;

    @Override
    public Validador setSiguiente(Validador siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    @Override
    public Validador getSiguiente() {
        return siguiente;
    }
}
