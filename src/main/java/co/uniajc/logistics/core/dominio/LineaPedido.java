package co.uniajc.logistics.core.dominio;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Línea de pedido: asocia un {@link Producto} con una cantidad solicitada.
 *
 * <p>Es inmutable: la cantidad se fija al construir la línea y no puede modificarse.</p>
 */
public final class LineaPedido {

    private final Producto producto;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto de la línea es obligatorio");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    /**
     * Subtotal de la línea (precio unitario × cantidad).
     */
    public BigDecimal getSubtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    /**
     * Peso total de la línea (peso unitario × cantidad).
     */
    public BigDecimal getPesoTotal() {
        return producto.getPesoKg().multiply(BigDecimal.valueOf(cantidad));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LineaPedido otra)) return false;
        return Objects.equals(producto, otra.producto) && cantidad == otra.cantidad;
    }

    @Override
    public int hashCode() {
        return Objects.hash(producto, cantidad);
    }

    @Override
    public String toString() {
        return cantidad + " × " + producto.getNombre() + " = $" + getSubtotal();
    }
}
