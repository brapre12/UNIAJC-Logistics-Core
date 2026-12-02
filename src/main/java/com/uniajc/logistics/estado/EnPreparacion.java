package com.uniajc.logistics.estado;
import com.uniajc.logistics.dominio.Pedido;
public class EnPreparacion extends EstadoBase {
    public String nombre() { return "EnPreparacion"; }
    public void enviar(Pedido p) { p.cambiarEstadoInterno(new Enviado()); }
    public void cancelar(Pedido p) { p.cambiarEstadoInterno(new Cancelado()); }
}
