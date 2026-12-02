package co.uniajc.logistics.core;

import co.uniajc.logistics.core.dominio.Cliente;
import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.dominio.Producto;
import co.uniajc.logistics.core.envio.EnvioEstandar;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Fábrica de objetos de prueba compartidos por las pruebas unitarias.
 *
 * <p>Centraliza la construcción de clientes, productos, direcciones y pedidos
 * típicos para evitar duplicación entre las distintas clases de test.</p>
 */
public final class DatosDePrueba {

    public static final Set<String> ZONAS_CUBIERTAS = Set.of(
            "Norteamérica", "Centroamérica", "Sudamérica", "Europa", "Asia"
    );

    public static final BigDecimal UMBRAL_FRAUDE = new BigDecimal("2000000");

    private DatosDePrueba() {
    }

    public static Direccion direccionSudamerica() {
        return new Direccion("Calle 12 #34-56", "Cali", "Colombia", "Sudamérica");
    }

    public static Direccion direccionZonaNoCubierta() {
        return new Direccion("Sector X", "Ciudad Libre", "Isla Remota", "Antártida");
    }

    public static Cliente clienteConHistorial() {
        return new Cliente("C001", "Ana Pérez", "ana@correo.com", true, direccionSudamerica());
    }

    public static Cliente clienteSinHistorial() {
        return new Cliente("C002", "Luis Gómez", "luis@correo.com", false, direccionSudamerica());
    }

    public static Producto laptop() {
        return new Producto("P001", "Laptop Dell", new BigDecimal("2500000"), new BigDecimal("2.5"), 10);
    }

    public static Producto mouse() {
        return new Producto("P002", "Mouse Logitech", new BigDecimal("80000"), new BigDecimal("0.2"), 50);
    }

    public static Producto productoSinStock() {
        return new Producto("P099", "Monitor 32\"", new BigDecimal("3200000"), new BigDecimal("7.0"), 0);
    }

    public static EstrategiaEnvio envioEstandar() {
        return new EnvioEstandar();
    }

    /**
     * Pedido válido: cliente con historial, producto con stock, zona cubierta.
     */
    public static Pedido pedidoValido() {
        LineaPedido linea = new LineaPedido(mouse(), 2);
        return new Pedido(clienteConHistorial(), List.of(linea), direccionSudamerica(), envioEstandar());
    }

    /**
     * Pedido de monto elevado realizado por cliente sin historial (debe ser rechazado por fraude).
     */
    public static Pedido pedidoRiesgosoFraude() {
        LineaPedido linea = new LineaPedido(laptop(), 1);
        return new Pedido(clienteSinHistorial(), List.of(linea), direccionSudamerica(), envioEstandar());
    }

    /**
     * Pedido hacia una zona no cubierta por la red logística.
     */
    public static Pedido pedidoSinCobertura() {
        LineaPedido linea = new LineaPedido(mouse(), 1);
        return new Pedido(clienteConHistorial(), List.of(linea), direccionZonaNoCubierta(), envioEstandar());
    }

    /**
     * Pedido con producto sin stock suficiente.
     */
    public static Pedido pedidoSinStock() {
        LineaPedido linea = new LineaPedido(productoSinStock(), 1);
        return new Pedido(clienteConHistorial(), List.of(linea), direccionSudamerica(), envioEstandar());
    }
}
