package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.dominio.Pedido;

import java.math.BigDecimal;

/**
 * Validador de fraude: rechaza pedidos cuyo monto supera un umbral de riesgo
 * cuando el cliente no tiene historial previo de compras.
 *
 * <p>Responsabilidad única: solo aplica la regla de fraude. La verificación de
 * stock y cobertura la hacen los demás validadores de la cadena.</p>
 *
 * <p>El umbral es configurable en el constructor, lo que permite ajustarlo sin
 * modificar el validador (OCP).</p>
 */
public class ValidadorDeFraude extends ValidadorAbstracto {

    public static final String NOMBRE = "ValidadorDeFraude";

    private final BigDecimal umbralRiesgo;

    public ValidadorDeFraude(BigDecimal umbralRiesgo) {
        this.umbralRiesgo = umbralRiesgo;
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public ResultadoValidacion ejecutar(Pedido pedido) {
        boolean clienteConHistorial = pedido.getCliente().isTieneHistorialPrevio();
        BigDecimal subtotal = pedido.getSubtotal();

        if (!clienteConHistorial && subtotal.compareTo(umbralRiesgo) > 0) {
            return ResultadoValidacion.fallido(NOMBRE,
                    "Monto $" + subtotal + " supera el umbral de riesgo $"
                            + umbralRiesgo + " y el cliente '"
                            + pedido.getCliente().getNombre()
                            + "' no tiene historial previo de compras.");
        }
        return ResultadoValidacion.ok();
    }
}
