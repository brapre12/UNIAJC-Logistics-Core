package com.uniajc.logistics.eventos;
import java.util.*;
/** Se suscribe únicamente a pagos; no necesita inspeccionar otros estados. */
public class BodegaListener implements ObservadorEstado {
    private final List<String> ordenes = new ArrayList<>();
    public void actualizar(EventoEstadoPedido e) { ordenes.add("Orden de alistamiento para pedido #" + e.pedidoId()); }
    public List<String> ordenes() { return List.copyOf(ordenes); }
}
