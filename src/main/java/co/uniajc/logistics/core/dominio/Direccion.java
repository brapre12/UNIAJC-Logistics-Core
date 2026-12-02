package co.uniajc.logistics.core.dominio;

import java.util.Objects;

/**
 * Objeto de valor que representa una dirección de envío física.
 *
 * <p>Es inmutable: una vez construida, sus atributos no pueden modificarse.
 * El cambio de dirección se modela mediante el comando {@code CambiarDireccionCommand},
 * el cual sustituye la dirección del pedido por una nueva instancia.</p>
 */
public final class Direccion {

    private final String calle;
    private final String ciudad;
    private final String pais;
    private final String zonaGeografica;

    public Direccion(String calle, String ciudad, String pais, String zonaGeografica) {
        if (calle == null || calle.isBlank()) {
            throw new IllegalArgumentException("La calle es obligatoria");
        }
        if (ciudad == null || ciudad.isBlank()) {
            throw new IllegalArgumentException("La ciudad es obligatoria");
        }
        if (pais == null || pais.isBlank()) {
            throw new IllegalArgumentException("El país es obligatorio");
        }
        if (zonaGeografica == null || zonaGeografica.isBlank()) {
            throw new IllegalArgumentException("La zona geográfica es obligatoria");
        }
        this.calle = calle;
        this.ciudad = ciudad;
        this.pais = pais;
        this.zonaGeografica = zonaGeografica;
    }

    public String getCalle() {
        return calle;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public String getZonaGeografica() {
        return zonaGeografica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Direccion otra)) return false;
        return Objects.equals(calle, otra.calle)
                && Objects.equals(ciudad, otra.ciudad)
                && Objects.equals(pais, otra.pais)
                && Objects.equals(zonaGeografica, otra.zonaGeografica);
    }

    @Override
    public int hashCode() {
        return Objects.hash(calle, ciudad, pais, zonaGeografica);
    }

    @Override
    public String toString() {
        return calle + ", " + ciudad + ", " + pais + " (zona: " + zonaGeografica + ")";
    }
}
