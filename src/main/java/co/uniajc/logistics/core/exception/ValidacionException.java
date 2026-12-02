package co.uniajc.logistics.core.exception;

/**
 * Se lanza cuando la cadena de validación rechaza un pedido.
 *
 * <p>Contiene el motivo exacto del rechazo, el cual debe registrarse
 * en el resultado de validación para informar al cliente o al operador.</p>
 */
public class ValidacionException extends LogisticsException {

    private static final long serialVersionUID = 1L;

    private final String nombreValidador;

    public ValidacionException(String nombreValidador, String motivo) {
        super("Validación rechazada por " + nombreValidador + ": " + motivo);
        this.nombreValidador = nombreValidador;
    }

    public String getNombreValidador() {
        return nombreValidador;
    }
}
