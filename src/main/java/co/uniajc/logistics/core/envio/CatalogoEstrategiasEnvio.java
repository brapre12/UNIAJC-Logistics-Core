package co.uniajc.logistics.core.envio;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registro de estrategias de envío disponibles para las interfaces.
 * Para incorporar una modalidad nueva basta con registrarla aquí; los clientes
 * no necesitan cadenas switch/if para decidir qué estrategia instanciar.
 */
public final class CatalogoEstrategiasEnvio {

    private static final Map<String, Supplier<EstrategiaEnvio>> CREADORES = Map.of(
            "Estándar", EnvioEstandar::new,
            "Express", EnvioExpress::new,
            "Internacional", EnvioInternacional::new,
            "Dron", EnvioDron::new
    );

    private static final List<String> MODALIDADES = List.of(
            "Estándar", "Express", "Internacional", "Dron"
    );

    private CatalogoEstrategiasEnvio() {
    }

    public static List<String> modalidades() {
        return MODALIDADES;
    }

    public static EstrategiaEnvio crear(String modalidad) {
        Supplier<EstrategiaEnvio> creador = CREADORES.get(modalidad);
        return java.util.Optional.ofNullable(creador)
                .map(Supplier::get)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Modalidad de envío no disponible: " + modalidad));
    }
}
