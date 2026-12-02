package com.uniajc.logistics.envio;
import com.uniajc.logistics.dominio.Pedido;
public class EnvioExpress implements EstrategiaEnvio {
    public String nombre() { return "Express"; }
    public double calcular(Pedido p) { return 8000 * 1.8 + 6500 + p.pesoTotal() * 500; }
}
