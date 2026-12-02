package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Modalidad estándar: tarifa base fija más un adicional según el peso del pedido.
 *
 * <p>Fórmula: {@code TARIFA_BASE + (COSTO_POR_KG × pesoTotalKg)}.</p>
 */
public class EnvioEstandar implements EstrategiaEnvio {

    public static final String NOMBRE = "Envío Estándar";

    private static final BigDecimal TARIFA_BASE = new BigDecimal("5000");
    private static final BigDecimal COSTO_POR_KG = new BigDecimal("1000");

    @Override
    public BigDecimal calcularCosto(Pedido pedido) {
        return TARIFA_BASE.add(
                COSTO_POR_KG.multiply(pedido.getPesoTotalKg())
        ).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
