package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Modalidad experimental: entrega por dron.
 *
 * <p>Esta estrategia se incorpora para demostrar el cumplimiento del principio
 * Abierto/Cerrado (OCP): existió el sistema sin ella, y al añadirla NO se modificó
 * ninguna clase existente (ni {@link Pedido}, ni {@link EstrategiaEnvio},
 * ni las demás estrategias concretas).</p>
 *
 * <p>Fórmula: {@code TARIFA_BASE_DRON + (COSTO_POR_KG × peso) + RECARGO_ALTITUD}.</p>
 */
public class EnvioDron implements EstrategiaEnvio {

    public static final String NOMBRE = "Envío por Dron";

    private static final BigDecimal TARIFA_BASE_DRON = new BigDecimal("7000");
    private static final BigDecimal COSTO_POR_KG = new BigDecimal("2000");
    private static final BigDecimal RECARGO_ALTITUD = new BigDecimal("1500");

    @Override
    public BigDecimal calcularCosto(Pedido pedido) {
        return TARIFA_BASE_DRON
                .add(COSTO_POR_KG.multiply(pedido.getPesoTotalKg()))
                .add(RECARGO_ALTITUD)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
