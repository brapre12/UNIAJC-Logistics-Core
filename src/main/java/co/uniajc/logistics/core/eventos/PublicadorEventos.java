package co.uniajc.logistics.core.eventos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Componente central del patrón Observer.
 *
 * <p>Mantiene un mapa de suscripciones {@code tipo de evento → lista de observadores}.
 * Los observadores se suscriben al tipo concreto de evento que les interesa.</p>
 *
 * <p>Cumple el principio Abierto/Cerrado: añadir un nuevo observador no requiere
 * modificar esta clase ni las clases existentes; basta con suscribirlo al tipo
 * de evento deseado.</p>
 *
 * <p>Mecanismo de publicación: cuando se publica un evento {@code E}, se notifica
 * a todos los observadores suscritos a {@code E.class} y también a los suscritos
 * a cualquier superclase de {@code E} (esto último permite que un observador
 * genérico se suscriba a {@link EventoPedido} y reciba todos los eventos).</p>
 */
public class PublicadorEventos {

    private final Map<Class<? extends EventoPedido>, List<Observador<? extends EventoPedido>>> suscriptores;

    public PublicadorEventos() {
        this.suscriptores = new HashMap<>();
    }

    /**
     * Suscribe un observador al tipo de evento indicado.
     *
     * @param tipoEvento   clase del evento (por ejemplo {@code EventoPedidoPagado.class}).
     * @param observador   observador que será notificado.
     * @param <T>          tipo del evento.
     */
    public <T extends EventoPedido> void suscribir(Class<T> tipoEvento, Observador<T> observador) {
        Objects.requireNonNull(tipoEvento, "El tipo de evento no puede ser nulo");
        Objects.requireNonNull(observador, "El observador no puede ser nulo");
        suscriptores.computeIfAbsent(tipoEvento, k -> new ArrayList<>()).add(observador);
    }

    /**
     * Publica un evento a todos los observadores suscritos a su tipo o a sus supertipos.
     */
    @SuppressWarnings("unchecked")
    public void publicar(EventoPedido evento) {
        Objects.requireNonNull(evento, "El evento no puede ser nulo");
        suscriptores.forEach((tipo, lista) -> {
            if (tipo.isAssignableFrom(evento.getClass())) {
                for (Observador<? extends EventoPedido> obs : lista) {
                    ((Observador<EventoPedido>) obs).manejar(evento);
                }
            }
        });
    }

    /**
     * Elimina todas las suscripciones (útil en pruebas).
     */
    public void limpiar() {
        suscriptores.clear();
    }

    /**
     * Devuelve la cantidad total de suscripciones registradas (para inspección / pruebas).
     */
    public int cantidadSuscripciones() {
        return suscriptores.values().stream().mapToInt(List::size).sum();
    }
}
