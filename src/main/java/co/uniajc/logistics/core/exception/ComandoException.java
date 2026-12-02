package co.uniajc.logistics.core.exception;

/**
 * Se lanza cuando ocurre un error al ejecutar o deshacer un comando
 * administrativo (por ejemplo, intentar deshacer una operación sobre un
 * pedido ya enviado).
 */
public class ComandoException extends LogisticsException {

    private static final long serialVersionUID = 1L;

    public ComandoException(String mensaje) {
        super(mensaje);
    }

    public ComandoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
