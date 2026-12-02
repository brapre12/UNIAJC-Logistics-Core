package co.uniajc.logistics.core.dominio;

import java.util.Objects;

/**
 * Entidad que representa al cliente que realiza el pedido.
 *
 * <p>El atributo {@code tieneHistorialPrevio} es utilizado por
 * {@code ValidadorDeFraude} para decidir si un monto elevado implica riesgo.</p>
 */
public class Cliente {

    private final String id;
    private final String nombre;
    private final String email;
    private final boolean tieneHistorialPrevio;
    private final Direccion direccionPrincipal;

    public Cliente(String id, String nombre, String email,
                   boolean tieneHistorialPrevio, Direccion direccionPrincipal) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del cliente es obligatorio");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del cliente es obligatorio");
        }
        if (direccionPrincipal == null) {
            throw new IllegalArgumentException("La dirección principal es obligatoria");
        }
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.tieneHistorialPrevio = tieneHistorialPrevio;
        this.direccionPrincipal = direccionPrincipal;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public boolean isTieneHistorialPrevio() {
        return tieneHistorialPrevio;
    }

    public Direccion getDireccionPrincipal() {
        return direccionPrincipal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente otra)) return false;
        return Objects.equals(id, otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + email + ")";
    }
}
