package co.uniajc.logistics.core.estado;

import java.util.Map;

/**
 * Catálogo de estados conocidos del sistema, accesible por nombre.
 *
 * <p>Útil para la capa de presentación y pruebas cuando se quiere referenciar
 * un estado por su nombre legible sin instanciarlo directamente.</p>
 *
 * <p>Esta clase NO participa en las decisiones de comportamiento del pedido
 * (eso lo hace el patrón State polimórfico); solo provee un mecanismo de
 * consulta estática.</p>
 */
public final class CatalogoEstados {

    private static final Map<String, EstadoPedido> ESTADOS = Map.of(
            PendienteEstado.NOMBRE, new PendienteEstado(),
            PagadoEstado.NOMBRE, new PagadoEstado(),
            EnPreparacionEstado.NOMBRE, new EnPreparacionEstado(),
            EnviadoEstado.NOMBRE, new EnviadoEstado(),
            EntregadoEstado.NOMBRE, new EntregadoEstado(),
            CanceladoEstado.NOMBRE, new CanceladoEstado()
    );

    private CatalogoEstados() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Devuelve una instancia inmutable del estado identificado por su nombre.
     *
     * @throws IllegalArgumentException si el nombre no corresponde a ningún estado.
     */
    public static EstadoPedido porNombre(String nombre) {
        EstadoPedido estado = ESTADOS.get(nombre);
        if (estado == null) {
            throw new IllegalArgumentException("Estado desconocido: " + nombre);
        }
        return estado;
    }

    /**
     * Devuelve todos los nombres de estados conocidos.
     */
    public static java.util.Set<String> nombres() {
        return ESTADOS.keySet();
    }
}
