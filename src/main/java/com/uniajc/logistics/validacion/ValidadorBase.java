package com.uniajc.logistics.validacion;
import com.uniajc.logistics.dominio.Pedido;
abstract class ValidadorBase implements ValidadorPedido {
    private ValidadorPedido siguiente;
    public ValidadorPedido siguiente(ValidadorPedido v) { siguiente = v; return this; }
    protected void continuar(Pedido p) { if (siguiente != null) siguiente.validar(p); }
}
