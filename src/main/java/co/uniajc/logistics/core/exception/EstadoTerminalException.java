package co.uniajc.logistics.core.exception;

/**
 * Se lanza cuando se intenta modificar un pedido que se encuentra en un estado
 * terminal (por ejemplo {@code Entregado}) o cuando se intenta deshacer una
 * operación administrativa sobre un pedido ya {@code Enviado}.
 */
public class EstadoTerminalException extends LogisticsException {

    private static final long serialVersionUID = 1L;

    private final String estadoActual;

    public EstadoTerminalException(String estadoActual, String operacionIntentada) {
        super("Operación '" + operacionIntentada
                + "' no permitida: el pedido se encuentra en estado terminal '"
                + estadoActual + "'.");
        this.estadoActual = estadoActual;
    }

    public String getEstadoActual() {
        return estadoActual;
    }
}
