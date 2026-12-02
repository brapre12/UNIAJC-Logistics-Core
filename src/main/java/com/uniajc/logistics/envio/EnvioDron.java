package com.uniajc.logistics.envio;
import com.uniajc.logistics.dominio.Pedido;
/** Ejemplo OCP: estrategia nueva que se agrega sin modificar Pedido ni el servicio. */
public class EnvioDron implements EstrategiaEnvio {
    public String nombre() { return "Dron"; }
    public double calcular(Pedido p) { return 15000 + p.pesoTotal() * 2200; }
}
