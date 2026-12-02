package com.uniajc.logistics.comandos;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
public class AplicarDescuentoCommand implements ComandoPedido {
    private final Pedido pedido; private final double porcentaje; private double anterior; private boolean ejecutado;
    public AplicarDescuentoCommand(Pedido p, double porcentaje) { this.pedido=p; this.porcentaje=porcentaje; }
    public void execute() {
        if (pedido.estaEnviado()) throw new ReglaNegocioException("No se puede modificar un pedido enviado");
        if (porcentaje <= 0 || porcentaje > 100) throw new ReglaNegocioException("Descuento debe estar entre 0 y 100");
        anterior=pedido.descuentoPorcentaje(); pedido.setDescuentoPorcentaje(porcentaje); ejecutado=true;
    }
    public void undo() {
        if (!ejecutado) throw new ReglaNegocioException("El comando no se ha ejecutado");
        if (pedido.estaEnviado()) throw new ReglaNegocioException("No se permite deshacer después del envío");
        pedido.setDescuentoPorcentaje(anterior); ejecutado=false;
    }
    public String descripcion() { return "Aplicar descuento " + porcentaje + "%"; }
}
