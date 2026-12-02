package com.uniajc.logistics.validacion;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
import java.util.Set;
public class ValidadorDeCobertura extends ValidadorBase {
    private final Set<String> zonas;
    public ValidadorDeCobertura(Set<String> zonas) { this.zonas = zonas; }
    public void validar(Pedido p) {
        if (!zonas.contains(p.zonaDestino().toLowerCase()))
            throw new ReglaNegocioException("No existe cobertura logística para la zona: " + p.zonaDestino());
        continuar(p);
    }
}
