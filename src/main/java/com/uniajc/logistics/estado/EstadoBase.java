package com.uniajc.logistics.estado;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
abstract class EstadoBase implements EstadoPedido {
    protected void invalido(String accion) { throw new ReglaNegocioException("No se puede " + accion + " desde " + nombre()); }
    public void pagar(Pedido p) { invalido("pagar"); }
    public void preparar(Pedido p) { invalido("iniciar preparación"); }
    public void enviar(Pedido p) { invalido("enviar"); }
    public void entregar(Pedido p) { invalido("entregar"); }
    public void cancelar(Pedido p) { invalido("cancelar"); }
}
