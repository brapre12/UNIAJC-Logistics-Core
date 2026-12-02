package com.uniajc.logistics.estado;
import com.uniajc.logistics.dominio.Pedido;
public class Pendiente extends EstadoBase {
    public String nombre() { return "Pendiente"; }
    public void pagar(Pedido p) { p.cambiarEstadoInterno(new Pagado()); }
    public void cancelar(Pedido p) { p.cambiarEstadoInterno(new Cancelado()); }
}
