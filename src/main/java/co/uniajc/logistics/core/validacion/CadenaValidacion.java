package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.dominio.Pedido;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Orquestador de la cadena de responsabilidad.
 *
 * <p>Mantiene el primer validador de la cadena y permite:</p>
 * <ul>
 *   <li>{@link #agregar(Validador)}: añade un validador al final de la cadena.</li>
 *   <li>{@link #quitar(Class)}: elimina un validador por su tipo.</li>
 *   <li>{@link #reordenar(Validador...)}: reconstruye la cadena con el orden indicado.</li>
 *   <li>{@link #validar(Pedido)}: procesa el pedido completo.</li>
 * </ul>
 *
 * <p>El núcleo del sistema no necesita modificarse cuando se agregan, quitan o
 * reordenan validadores: estos cambios se realizan sobre esta clase, que es
 * configurable en tiempo de ejecución.</p>
 */
public class CadenaValidacion {

    private Validador primero;
    private Validador ultimo;

    /**
     * Construye una cadena vacía. Útil para configuraciones dinámicas.
     */
    public CadenaValidacion() {
        this.primero = null;
        this.ultimo = null;
    }

    /**
     * Construye una cadena con los validadores indicados, en el orden dado.
     */
    public CadenaValidacion(Validador... validadores) {
        this();
        Arrays.stream(validadores).forEach(this::agregar);
    }

    /**
     * Agrega un validador al final de la cadena.
     *
     * @return esta instancia, para encadenamiento fluido.
     */
    public CadenaValidacion agregar(Validador validador) {
        Objects.requireNonNull(validador, "El validador no puede ser nulo");
        if (primero == null) {
            primero = validador;
            ultimo = validador;
        } else {
            ultimo.setSiguiente(validador);
            ultimo = validador;
        }
        return this;
    }

    /**
     * Elimina el primer validador cuya clase coincida con la indicada.
     *
     * @return {@code true} si se eliminó algún validador.
     */
    public boolean quitar(Class<? extends Validador> claseValidador) {
        if (primero == null) {
            return false;
        }
        if (primero.getClass().equals(claseValidador)) {
            primero = primero.getSiguiente();
            if (primero == null) {
                ultimo = null;
            }
            return true;
        }
        Validador actual = primero;
        while (actual.getSiguiente() != null) {
            if (actual.getSiguiente().getClass().equals(claseValidador)) {
                Validador eliminado = actual.getSiguiente();
                actual.setSiguiente(eliminado.getSiguiente());
                if (eliminado == ultimo) {
                    ultimo = actual;
                }
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Reconstruye la cadena con el orden indicado, descartando la configuración previa.
     */
    public CadenaValidacion reordenar(Validador... validadores) {
        this.primero = null;
        this.ultimo = null;
        Arrays.stream(validadores).forEach(this::agregar);
        return this;
    }

    /**
     * Procesa el pedido: si la cadena está vacía, se considera válido.
     */
    public ResultadoValidacion validar(Pedido pedido) {
        if (primero == null) {
            return ResultadoValidacion.ok();
        }
        return primero.validar(pedido, ResultadoValidacion.ok());
    }

    /**
     * Devuelve la lista ordenada de validadores actuales (para inspección / logging).
     */
    public List<Validador> validadores() {
        List<Validador> lista = new ArrayList<>();
        Validador actual = primero;
        while (actual != null) {
            lista.add(actual);
            actual = actual.getSiguiente();
        }
        return lista;
    }
}
