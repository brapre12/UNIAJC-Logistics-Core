package com.uniajc.logistics.envio;
import com.uniajc.logistics.dominio.Pedido;
public class EnvioEstandar implements EstrategiaEnvio {
    public String nombre() { return "Estándar"; }
    public double calcular(Pedido p) { return 8000 + p.pesoTotal() * 1200; }
}
