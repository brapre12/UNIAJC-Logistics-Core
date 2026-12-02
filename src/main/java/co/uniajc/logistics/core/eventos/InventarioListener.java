package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;

/** Descuenta existencias una sola vez cuando el pedido alcanza el estado Entregado. */
public class InventarioListener implements Observador<EventoPedidoEntregado> {
    @Override
    public void manejar(EventoPedidoEntregado evento) {
        Pedido pedido = evento.getPedido();
        // Primero validar todas las líneas para evitar descuentos parciales.
        for (LineaPedido linea : pedido.getLineas()) {
            if (linea.getCantidad() > linea.getProducto().getStockDisponible()) {
                throw new IllegalStateException("Stock insuficiente al entregar "
                        + linea.getProducto().getNombre() + ". Disponible: "
                        + linea.getProducto().getStockDisponible() + ", solicitado: "
                        + linea.getCantidad());
            }
        }
        for (LineaPedido linea : pedido.getLineas()) {
            linea.getProducto().reducirStock(linea.getCantidad());
        }
    }
}
