package com.uniajc.logistics.envio;
import com.uniajc.logistics.dominio.Pedido;
public interface EstrategiaEnvio {
    String nombre();
    double calcular(Pedido pedido);
}
