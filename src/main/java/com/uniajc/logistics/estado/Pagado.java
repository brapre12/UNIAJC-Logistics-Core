package com.uniajc.logistics.estado;
import com.uniajc.logistics.dominio.Pedido;
public class Pagado extends EstadoBase {
    public String nombre() { return "Pagado"; }
    public void preparar(Pedido p) { p.cambiarEstadoInterno(new EnPreparacion()); }
    public void cancelar(Pedido p) { p.cambiarEstadoInterno(new Cancelado()); }
}
