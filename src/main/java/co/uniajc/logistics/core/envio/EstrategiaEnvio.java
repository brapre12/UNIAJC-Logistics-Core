package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;

/**
 * Interfaz común del patrón Strategy para el cálculo del costo de envío.
 *
 * <p>Cada implementación encapsula una modalidad distinta de despacho y
 * computa el costo de forma independiente, sin necesidad de condicionales
 * en el cliente ni en el {@link Pedido}.</p>
 *
 * <p>El principio Abierto/Cerrado (OCP) se cumple: nuevas modalidades
 * (por ejemplo {@code EnvioDron}, {@code RetiroEnPunto}) pueden agregarse
 * implementando esta interfaz sin modificar las clases existentes.</p>
 */
public interface EstrategiaEnvio {

    /**
     * Calcula el costo de envío para el pedido dado.
     *
     * @param pedido Pedido cuyo envío se desea cotizar.
     * @return Monto del costo de envío.
     */
    BigDecimal calcularCosto(Pedido pedido);

    /**
     * Nombre legible de la modalidad de envío.
     */
    String getNombre();
}
