package com.uniajc.logistics.validacion;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
public class ValidadorDeFraude extends ValidadorBase {
    private final double umbral;
    public ValidadorDeFraude(double umbral) { this.umbral = umbral; }
    public void validar(Pedido p) {
        if (p.subtotal() > umbral && !p.cliente().tieneHistorial())
            throw new ReglaNegocioException("Pedido rechazado por riesgo: cliente sin historial y monto superior a " + umbral);
        continuar(p);
    }
}
