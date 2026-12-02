package com.uniajc.logistics.comandos;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
public class CambiarDireccionCommand implements ComandoPedido {
    private final Pedido pedido; private final String nueva; private String anterior; private boolean ejecutado;
    public CambiarDireccionCommand(Pedido p, String nueva) { this.pedido=p; this.nueva=nueva; }
    public void execute() {
        if (pedido.estaEnviado()) throw new ReglaNegocioException("No se puede cambiar la dirección después del envío");
        if (nueva == null || nueva.isBlank()) throw new ReglaNegocioException("La dirección es obligatoria");
        anterior=pedido.direccion(); pedido.setDireccion(nueva); ejecutado=true;
    }
    public void undo() {
        if (!ejecutado) throw new ReglaNegocioException("El comando no se ha ejecutado");
        if (pedido.estaEnviado()) throw new ReglaNegocioException("No se permite deshacer después del envío");
        pedido.setDireccion(anterior); ejecutado=false;
    }
    public String descripcion() { return "Cambiar dirección a " + nueva; }
}
