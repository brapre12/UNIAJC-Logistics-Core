package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Modalidad internacional: tarifa según la zona geográfica de destino más un
 * recargo arancelario fijo.
 *
 * <p>Fórmula: {@code TARIFA_POR_ZONA[zona] + RECARGO_ARANCELARIO}.</p>
 *
 * <p>El mapa de tarifas por zona es configurable en el constructor, lo que
 * permite que el servicio de envíos lo alimente con datos externos sin
 * modificar la lógica de la estrategia (OCP).</p>
 */
public class EnvioInternacional implements EstrategiaEnvio {

    public static final String NOMBRE = "Envío Internacional";

    private static final BigDecimal RECARGO_ARANCELARIO = new BigDecimal("8000");
    private static final BigDecimal TARIFA_DEFECTO = new BigDecimal("15000");

    private final Map<String, BigDecimal> tarifasPorZona;

    public EnvioInternacional() {
        this(Map.of(
                "Norteamérica", new BigDecimal("18000"),
                "Centroamérica", new BigDecimal("12000"),
                "Sudamérica", new BigDecimal("15000"),
                "Europa", new BigDecimal("22000"),
                "Asia", new BigDecimal("30000")
        ));
    }

    public EnvioInternacional(Map<String, BigDecimal> tarifasPorZona) {
        this.tarifasPorZona = Map.copyOf(tarifasPorZona);
    }

    @Override
    public BigDecimal calcularCosto(Pedido pedido) {
        String zona = pedido.getDireccionEnvio().getZonaGeografica();
        BigDecimal tarifaZona = tarifasPorZona.getOrDefault(zona, TARIFA_DEFECTO);
        return tarifaZona.add(RECARGO_ARANCELARIO).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
