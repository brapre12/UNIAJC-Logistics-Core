package com.uniajc.logistics.eventos;
import java.util.*;
import java.util.function.Predicate;

/** Publicador desacoplado con suscripciones generales y suscripciones filtradas por tipo de evento. */
public class BusEventos {
    private final List<ObservadorEstado> observadores = new ArrayList<>();
    private final List<Suscripcion> suscripciones = new ArrayList<>();
    public void suscribir(ObservadorEstado observador) { observadores.add(Objects.requireNonNull(observador)); }
    public void suscribirEstadoNuevo(String estadoNuevo, ObservadorEstado observador) {
        suscripciones.add(new Suscripcion(e -> estadoNuevo.equals(e.estadoNuevo()), Objects.requireNonNull(observador)));
    }
    public void publicar(EventoEstadoPedido evento) {
        List.copyOf(observadores).forEach(o -> o.actualizar(evento));
        List.copyOf(suscripciones).stream().filter(s -> s.filtro().test(evento))
            .forEach(s -> s.observador().actualizar(evento));
    }
    private record Suscripcion(Predicate<EventoEstadoPedido> filtro, ObservadorEstado observador) {}
}
