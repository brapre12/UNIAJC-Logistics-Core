package com.uniajc.logistics.comandos;
import java.util.*;
import com.uniajc.logistics.exception.ReglaNegocioException;
public class HistorialComandos {
    private final Deque<ComandoPedido> historial = new ArrayDeque<>();
    public void ejecutar(ComandoPedido c) { c.execute(); historial.push(c); }
    public void deshacerUltimo() {
        if (historial.isEmpty()) throw new ReglaNegocioException("No hay operaciones para deshacer");
        historial.peek().undo(); historial.pop();
    }
    public List<String> consultar() { return historial.stream().map(ComandoPedido::descripcion).toList(); }
}
