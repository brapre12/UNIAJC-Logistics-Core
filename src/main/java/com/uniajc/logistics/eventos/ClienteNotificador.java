package com.uniajc.logistics.eventos;
import java.util.*;
public class ClienteNotificador implements ObservadorEstado {
    private final List<String> mensajes = new ArrayList<>();
    public void actualizar(EventoEstadoPedido e) { mensajes.add("Pedido #" + e.pedidoId() + ": " + e.estadoNuevo()); }
    public List<String> mensajes() { return List.copyOf(mensajes); }
}
