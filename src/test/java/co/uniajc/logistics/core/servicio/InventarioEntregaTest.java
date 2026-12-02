package co.uniajc.logistics.core.servicio;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.dominio.Producto;
import co.uniajc.logistics.core.eventos.PublicadorEventos;
import co.uniajc.logistics.core.repository.PedidoRepositoryEnMemoria;
import co.uniajc.logistics.core.validacion.CadenaValidacion;
import co.uniajc.logistics.core.validacion.ValidadorDeCobertura;
import co.uniajc.logistics.core.validacion.ValidadorDeFraude;
import co.uniajc.logistics.core.validacion.ValidadorDeStock;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventarioEntregaTest {
    @Test
    void descuentaStockAlEntregarPedidoYNoAntes() {
        Producto producto = DatosDePrueba.mouse();
        Pedido pedido;
        ServicioPedidos servicio = new ServicioPedidos(
                new CadenaValidacion(new ValidadorDeStock(),
                        new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE),
                        new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS)),
                new PublicadorEventos(), new PedidoRepositoryEnMemoria());
        pedido = servicio.crearPedido(DatosDePrueba.clienteConHistorial(),
                List.of(new LineaPedido(producto, 3)), DatosDePrueba.direccionSudamerica(),
                DatosDePrueba.envioEstandar());
        assertTrue(servicio.procesarPedido(pedido).isValido());
        int stockInicial = producto.getStockDisponible();
        servicio.pagarPedido(pedido);
        servicio.prepararPedido(pedido);
        servicio.enviarPedido(pedido);
        assertEquals(stockInicial, producto.getStockDisponible());
        servicio.entregarPedido(pedido);
        assertEquals(stockInicial - 3, producto.getStockDisponible());
    }
}
