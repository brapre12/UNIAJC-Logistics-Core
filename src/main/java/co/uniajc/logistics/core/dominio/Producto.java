package co.uniajc.logistics.core.dominio;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidad que representa un producto del catálogo de UNIAJC Logistics.
 *
 * <p>El producto mantiene su propio stock disponible, el cual es consultado
 * por {@code ValidadorDeStock} durante la cadena de validación.</p>
 */
public class Producto {

    private final String id;
    private final String nombre;
    private final BigDecimal precio;
    private final BigDecimal pesoKg;
    private int stockDisponible;

    public Producto(String id, String nombre, BigDecimal precio, BigDecimal pesoKg, int stockDisponible) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del producto es obligatorio");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser mayor o igual a cero");
        }
        if (pesoKg == null || pesoKg.signum() < 0) {
            throw new IllegalArgumentException("El peso debe ser mayor o igual a cero");
        }
        if (stockDisponible < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.pesoKg = pesoKg;
        this.stockDisponible = stockDisponible;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    /**
     * Reduce el stock disponible en la cantidad indicada.
     *
     * @throws IllegalStateException si la cantidad excede el stock disponible.
     */
    public void reducirStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reducir debe ser positiva");
        }
        if (cantidad > stockDisponible) {
            throw new IllegalStateException(
                    "Stock insuficiente para el producto " + id + " (disponible: "
                            + stockDisponible + ", solicitado: " + cantidad + ")");
        }
        this.stockDisponible -= cantidad;
    }

    /**
     * Restaura stock (por ejemplo, tras deshacer un comando o cancelar un pedido).
     */
    public void restaurarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a restaurar debe ser positiva");
        }
        this.stockDisponible += cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto otra)) return false;
        return Objects.equals(id, otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + id + ") - $" + precio + " - stock: " + stockDisponible;
    }
}
