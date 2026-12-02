package com.uniajc.logistics.dominio;
public record Producto(String nombre, int cantidad, double precioUnitario, double pesoKg) {
    public Producto {
        if (nombre == null || nombre.isBlank() || cantidad < 1 || precioUnitario < 0 || pesoKg < 0)
            throw new IllegalArgumentException("Datos de producto inválidos");
    }
    public double subtotal() { return cantidad * precioUnitario; }
    public double pesoTotal() { return cantidad * pesoKg; }
}
