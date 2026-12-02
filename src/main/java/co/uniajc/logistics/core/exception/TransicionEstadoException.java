package co.uniajc.logistics.core.exception;

/**
 * Se lanza cuando se intenta realizar una transición de estado no permitida
 * por el ciclo de vida del pedido.
 *
 * <p>Ejemplo: pasar de {@code Pendiente} directamente a {@code EnPreparacion}
 * sin haber pasado por {@code Pagado}, o cancelar un pedido ya {@code Enviado}.</p>
 */
public class TransicionEstadoException extends LogisticsException {

    private static final long serialVersionUID = 1L;

    private final String estadoActual;
    private final String transicionIntentada;

    public TransicionEstadoException(String estadoActual, String transicionIntentada) {
        super("Transición inválida: no se puede '" + transicionIntentada
                + "' desde el estado '" + estadoActual + "'.");
        this.estadoActual = estadoActual;
        this.transicionIntentada = transicionIntentada;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public String getTransicionIntentada() {
        return transicionIntentada;
    }
}
