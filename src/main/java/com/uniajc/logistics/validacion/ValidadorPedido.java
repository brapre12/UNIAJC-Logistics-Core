package com.uniajc.logistics.validacion;
import com.uniajc.logistics.dominio.Pedido;
public interface ValidadorPedido {
    void validar(Pedido pedido);
    ValidadorPedido siguiente(ValidadorPedido siguiente);
}
