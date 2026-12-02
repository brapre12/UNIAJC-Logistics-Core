package co.uniajc.logistics.core.envio;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del patrón Strategy: modalidades de envío.
 *
 * <p>Verifican el cálculo independiente de cada estrategia, el cambio dinámico
 * y la incorporación de una nueva estrategia sin modificar clases existentes (OCP).</p>
 */
class EstrategiaEnvioTest {

    @Test
    @DisplayName("EnvioEstandar calcula correctamente tarifa base + peso")
    void envioEstandar_calculaCorrectamente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        // mouse() pesa 0.2 kg × 2 unidades = 0.4 kg
        // Costo esperado = 5000 + 1000 × 0.4 = 5400
        BigDecimal costo = new EnvioEstandar().calcularCosto(pedido);
        assertEquals(new BigDecimal("5400.00"), costo);
    }

    @Test
    @DisplayName("EnvioExpress calcula correctamente (tarifa × 1.8 + prioridad)")
    void envioExpress_calculaCorrectamente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        // Costo esperado = 5000 × 1.8 + 3000 = 9000 + 3000 = 12000
        BigDecimal costo = new EnvioExpress().calcularCosto(pedido);
        assertEquals(new BigDecimal("12000.00"), costo);
    }

    @Test
    @DisplayName("EnvioInternacional aplica tarifa por zona + recargo arancelario")
    void envioInternacional_calculaCorrectamente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        // Zona Sudamérica: 15000 + recargo 8000 = 23000
        BigDecimal costo = new EnvioInternacional().calcularCosto(pedido);
        assertEquals(new BigDecimal("23000.00"), costo);
    }

    @Test
    @DisplayName("6. Cambio dinámico de estrategia recalcula el total del pedido")
    void cambioDinamicoDeEstrategia_recalculaTotal() {
        Pedido pedido = DatosDePrueba.pedidoValido();

        BigDecimal totalEstandar = pedido.getTotal();
        pedido.setEstrategiaEnvio(new EnvioExpress());
        BigDecimal totalExpress = pedido.getTotal();
        pedido.setEstrategiaEnvio(new EnvioInternacional());
        BigDecimal totalInternacional = pedido.getTotal();

        assertNotEquals(totalEstandar, totalExpress, "El total debe cambiar al cambiar la estrategia");
        assertNotEquals(totalExpress, totalInternacional);
        // Diferencia entre Express y Estándar = 12000 - 5400 = 6600
        assertEquals(new BigDecimal("6600.00"), totalExpress.subtract(totalEstandar));
    }

    @Test
    @DisplayName("8. Incorporación de nueva estrategia EnvioDron sin modificar clases existentes (OCP)")
    void nuevaEstrategiaDron_noModificaClasesExistentes() {
        // Esta prueba demuestra OCP: EnvioDron fue añadida sin tocar EnvioEstandar/Express/Internacional.
        // El pedido puede usarla simplemente cambiando la estrategia, sin modificaciones.
        Pedido pedido = DatosDePrueba.pedidoValido();
        EstrategiaEnvio dron = new EnvioDron();

        pedido.setEstrategiaEnvio(dron);
        BigDecimal costo = pedido.getCostoEnvio();
        BigDecimal total = pedido.getTotal();

        assertNotNull(costo);
        assertTrue(costo.signum() > 0, "El costo de envío por dron debe ser positivo");
        assertEquals("Envío por Dron", dron.getNombre());

        // Verificación numérica: 7000 + 2000 × 0.4 + 1500 = 7000 + 800 + 1500 = 9300
        assertEquals(new BigDecimal("9300.00"), costo);
        assertEquals(pedido.getSubtotal().add(costo), total,
                "El total debe ser subtotal + costo de envío (sin descuento)");
    }

    @Test
    @DisplayName("Cada estrategia funciona de manera independiente")
    void estrategias_sonIndependientes() {
        Pedido p1 = DatosDePrueba.pedidoValido();
        Pedido p2 = DatosDePrueba.pedidoValido();
        Pedido p3 = DatosDePrueba.pedidoValido();
        Pedido p4 = DatosDePrueba.pedidoValido();

        p1.setEstrategiaEnvio(new EnvioEstandar());
        p2.setEstrategiaEnvio(new EnvioExpress());
        p3.setEstrategiaEnvio(new EnvioInternacional());
        p4.setEstrategiaEnvio(new EnvioDron());

        // Cuatro costos distintos, cuatro pedidos independientes
        assertNotEquals(p1.getCostoEnvio(), p2.getCostoEnvio());
        assertNotEquals(p2.getCostoEnvio(), p3.getCostoEnvio());
        assertNotEquals(p3.getCostoEnvio(), p4.getCostoEnvio());
    }
}
