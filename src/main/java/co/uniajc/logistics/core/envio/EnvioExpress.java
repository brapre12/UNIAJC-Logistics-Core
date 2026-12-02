package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Modalidad express: tarifa base × 1,8 más un adicional fijo por prioridad de despacho.
 *
 * <p>Fórmula: {@code (TARIFA_BASE × 1.8) + COSTO_PRIORIDAD}.</p>
 */
public class EnvioExpress implements EstrategiaEnvio {

    public static final String NOMBRE = "Envío Express";

    private static final BigDecimal TARIFA_BASE = new BigDecimal("5000");
    private static final BigDecimal FACTOR_EXPRESS = new BigDecimal("1.8");
    private static final BigDecimal COSTO_PRIORIDAD = new BigDecimal("3000");

    @Override
    public BigDecimal calcularCosto(Pedido pedido) {
        return TARIFA_BASE.multiply(FACTOR_EXPRESS)
                .add(COSTO_PRIORIDAD)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
