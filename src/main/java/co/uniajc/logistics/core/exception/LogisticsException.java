package co.uniajc.logistics.core.exception;

/**
 * Raíz de la jerarquía de excepciones de dominio de UNIAJC Logistics Core.
 *
 * <p>Todas las excepciones específicas del negocio heredan de esta clase,
 * lo que permite capturar de forma genérica cualquier error de dominio
 * y al mismo tiempo diferenciar el tipo exacto cuando se requiera.</p>
 */
public class LogisticsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LogisticsException(String mensaje) {
        super(mensaje);
    }

    public LogisticsException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
