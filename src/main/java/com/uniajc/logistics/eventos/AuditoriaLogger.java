package com.uniajc.logistics.eventos;
import java.util.*;
public class AuditoriaLogger implements ObservadorEstado {
    private final List<EventoEstadoPedido> historial = new ArrayList<>();
    public void actualizar(EventoEstadoPedido e) { historial.add(e); }
    public List<EventoEstadoPedido> historial() { return List.copyOf(historial); }
}
