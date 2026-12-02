package com.uniajc.logistics.estado;
import com.uniajc.logistics.dominio.Pedido;
public class Enviado extends EstadoBase {
    public String nombre() { return "Enviado"; }
    public void entregar(Pedido p) { p.cambiarEstadoInterno(new Entregado()); }
}
