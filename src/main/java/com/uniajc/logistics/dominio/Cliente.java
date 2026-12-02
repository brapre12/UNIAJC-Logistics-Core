package com.uniajc.logistics.dominio;
public record Cliente(String nombre, String correo, boolean tieneHistorial) {
    public Cliente {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        if (correo == null || correo.isBlank()) throw new IllegalArgumentException("El correo es obligatorio");
    }
}
