package com.uniajc.logistics.validacion;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.exception.ReglaNegocioException;
import java.util.Map;
public class ValidadorDeStock extends ValidadorBase {
    private final Map<String,Integer> inventario;
    public ValidadorDeStock(Map<String,Integer> inventario) { this.inventario = inventario; }
    public void validar(Pedido p) {
        p.productos().forEach(x -> { if (inventario.getOrDefault(x.nombre(), 0) < x.cantidad())
            throw new ReglaNegocioException("Stock insuficiente para: " + x.nombre()); });
        continuar(p);
    }
}
