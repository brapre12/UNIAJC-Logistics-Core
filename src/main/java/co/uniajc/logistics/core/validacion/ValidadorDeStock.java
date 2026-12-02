package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;

/**
 * Validador de stock: comprueba que cada producto del pedido tenga
 * disponibilidad suficiente en el inventario.
 *
 * <p>Responsabilidad única: solo verifica stock. No evalúa fraude ni cobertura.</p>
 */
public class ValidadorDeStock extends ValidadorAbstracto {

    public static final String NOMBRE = "ValidadorDeStock";

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public ResultadoValidacion ejecutar(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineas()) {
            int disponible = linea.getProducto().getStockDisponible();
            int solicitado = linea.getCantidad();
            if (disponible < solicitado) {
                return ResultadoValidacion.fallido(NOMBRE,
                        "Stock insuficiente para el producto '" + linea.getProducto().getNombre()
                                + "' (disponible: " + disponible + ", solicitado: " + solicitado + ")");
            }
        }
        return ResultadoValidacion.ok();
    }
}
