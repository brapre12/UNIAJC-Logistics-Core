package com.uniajc.logistics.envio;
import com.uniajc.logistics.dominio.Pedido;
public class EnvioInternacional implements EstrategiaEnvio {
    private final double tarifaZona;
    private final double recargoArancelario;
    public EnvioInternacional(double tarifaZona, double recargoArancelario) {
        if (tarifaZona < 0 || recargoArancelario < 0) throw new IllegalArgumentException("Tarifas inválidas");
        this.tarifaZona = tarifaZona; this.recargoArancelario = recargoArancelario;
    }
    public String nombre() { return "Internacional"; }
    public double calcular(Pedido p) { return tarifaZona + recargoArancelario; }
}
