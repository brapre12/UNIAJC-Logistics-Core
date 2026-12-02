package co.uniajc.logistics.core.validacion;

/**
 * Resultado inmutable de una validación de pedido.
 *
 * <p>Si la validación es exitosa, {@code valido} es {@code true} y {@code motivo}
 * es {@code null}. Si falla, {@code valido} es {@code false} y {@code motivo}
 * contiene el motivo exacto del rechazo.</p>
 */
public final class ResultadoValidacion {

    private final boolean valido;
    private final String nombreValidador;
    private final String motivo;

    private ResultadoValidacion(boolean valido, String nombreValidador, String motivo) {
        this.valido = valido;
        this.nombreValidador = nombreValidador;
        this.motivo = motivo;
    }

    /**
     * Crea un resultado exitoso.
     */
    public static ResultadoValidacion ok() {
        return new ResultadoValidacion(true, null, null);
    }

    /**
     * Crea un resultado fallido con el motivo exacto.
     */
    public static ResultadoValidacion fallido(String nombreValidador, String motivo) {
        return new ResultadoValidacion(false, nombreValidador, motivo);
    }

    public boolean isValido() {
        return valido;
    }

    public String getNombreValidador() {
        return nombreValidador;
    }

    public String getMotivo() {
        return motivo;
    }

    @Override
    public String toString() {
        return valido
                ? "Validación OK"
                : "Rechazado por " + nombreValidador + ": " + motivo;
    }
}
