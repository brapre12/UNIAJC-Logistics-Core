package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.dominio.Pedido;

import java.util.Set;

/**
 * Validador de cobertura: verifica que exista una ruta logística disponible
 * hacia la zona geográfica de la dirección de envío.
 *
 * <p>Responsabilidad única: solo valida cobertura geográfica. La lista de zonas
 * cubiertas es inyectable por el constructor, permitiendo que el servicio
 * la mantenga actualizada sin modificar el validador (OCP).</p>
 */
public class ValidadorDeCobertura extends ValidadorAbstracto {

    public static final String NOMBRE = "ValidadorDeCobertura";

    private final Set<String> zonasCubiertas;

    public ValidadorDeCobertura(Set<String> zonasCubiertas) {
        this.zonasCubiertas = Set.copyOf(zonasCubiertas);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public ResultadoValidacion ejecutar(Pedido pedido) {
        String zona = pedido.getDireccionEnvio().getZonaGeografica();
        if (!zonasCubiertas.contains(zona)) {
            return ResultadoValidacion.fallido(NOMBRE,
                    "No existe ruta logística disponible hacia la zona '" + zona
                            + "' (dirección: " + pedido.getDireccionEnvio() + ").");
        }
        return ResultadoValidacion.ok();
    }
}
