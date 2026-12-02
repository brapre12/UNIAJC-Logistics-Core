package co.uniajc.logistics.core.servicio;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.envio.EnvioExpress;
import co.uniajc.logistics.core.estado.EntregadoEstado;
import co.uniajc.logistics.core.estado.PagadoEstado;
import co.uniajc.logistics.core.eventos.PublicadorEventos;
import co.uniajc.logistics.core.repository.PedidoRepositoryEnMemoria;
import co.uniajc.logistics.core.validacion.CadenaValidacion;
import co.uniajc.logistics.core.validacion.ValidadorDeCobertura;
import co.uniajc.logistics.core.validacion.ValidadorDeFraude;
import co.uniajc.logistics.core.validacion.ValidadorDeStock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración del {@link ServicioPedidos}.
 *
 * <p>Estas pruebas verifican el flujo completo end-to-end, donde los cinco
 * patrones colaboran dentro de un mismo sistema (no como ejemplos aislados).</p>
 */
class ServicioPedidosTest {

    private ServicioPedidos servicio;

    @BeforeEach
    void configurar() {
        CadenaValidacion cadena = new CadenaValidacion(
                new ValidadorDeStock(),
                new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE),
                new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS)
        );
        PublicadorEventos publicador = new PublicadorEventos();
        servicio = new ServicioPedidos(cadena, publicador, new PedidoRepositoryEnMemoria());
    }

    @Test
    @DisplayName("Flujo end-to-end: crear → validar → pagar → preparar → enviar → entregar")
    void flujoCompletoExitoso() {
        // 1. Crear
        Pedido pedido = servicio.crearPedido(
                DatosDePrueba.clienteConHistorial(),
                java.util.List.of(new co.uniajc.logistics.core.dominio.LineaPedido(DatosDePrueba.mouse(), 2)),
                DatosDePrueba.direccionSudamerica(),
                new co.uniajc.logistics.core.envio.EnvioEstandar()
        );

        // 2. Procesar (validar)
        assertTrue(servicio.procesarPedido(pedido).isValido());

        // 3. Pagar
        servicio.pagarPedido(pedido);
        assertEquals(PagadoEstado.NOMBRE, pedido.getEstado().getNombre());

        // 4. Preparar
        servicio.prepararPedido(pedido);
        assertEquals("EnPreparacion", pedido.getEstado().getNombre());

        // 5. Enviar
        servicio.enviarPedido(pedido);
        assertEquals("Enviado", pedido.getEstado().getNombre());

        // 6. Entregar
        servicio.entregarPedido(pedido);
        assertEquals(EntregadoEstado.NOMBRE, pedido.getEstado().getNombre());

        // 7. Auditoría debe tener 4 transiciones
        assertEquals(4, servicio.getAuditoriaLogger().getHistorial().size());

        // 8. Cliente debe haber recibido 4 notificaciones
        assertEquals(4, servicio.getClienteNotificador().getNotificacionesEnviadas().size());

        // 9. Bodega debe tener 1 orden de alistamiento (al pagar)
        assertEquals(1, servicio.getBodegaListener().getOrdenesAlistamiento().size());
    }

    @Test
    @DisplayName("Cambio de estrategia de envío recalcula el total antes del pago")
    void cambioEstrategiaEnvio_recalculaTotal() {
        Pedido pedido = servicio.crearPedido(
                DatosDePrueba.clienteConHistorial(),
                java.util.List.of(new co.uniajc.logistics.core.dominio.LineaPedido(DatosDePrueba.mouse(), 2)),
                DatosDePrueba.direccionSudamerica(),
                new co.uniajc.logistics.core.envio.EnvioEstandar()
        );

        BigDecimal totalEstandar = pedido.getTotal();
        servicio.cambiarEstrategiaEnvio(pedido, new EnvioExpress());
        BigDecimal totalExpress = pedido.getTotal();

        assertNotEquals(totalEstandar, totalExpress);
        assertEquals("Envío Express", pedido.getEstrategiaEnvio().getNombre());
    }

    @Test
    @DisplayName("No se puede cambiar la estrategia de envío después del pago")
    void noSePuedeCambiarEstrategiaDespuesDelPago() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        pedido.pagar();

        assertThrows(co.uniajc.logistics.core.exception.TransicionEstadoException.class,
                () -> servicio.cambiarEstrategiaEnvio(pedido, new EnvioExpress()));
    }

    @Test
    @DisplayName("Aplicar descuento y deshacer mediante el servicio + historial")
    void aplicarDescuento_yDeshacer() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        BigDecimal totalOriginal = pedido.getTotal();

        servicio.aplicarDescuento(pedido, new BigDecimal("20"));
        assertTrue(pedido.getTotal().compareTo(totalOriginal) < 0);

        servicio.deshacerUltimoComando();
        assertEquals(totalOriginal, pedido.getTotal(),
                "Tras deshacer, el total debe restaurarse al original");
    }

    @Test
    @DisplayName("Cambio de dirección y deshacer mediante el servicio")
    void cambiarDireccion_yDeshacer() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        Direccion original = pedido.getDireccionEnvio();
        Direccion nueva = new Direccion("Cra 99 #10-20", "Medellín", "Colombia", "Sudamérica");

        servicio.cambiarDireccion(pedido, nueva);
        assertEquals(nueva, pedido.getDireccionEnvio());

        servicio.deshacerUltimoComando();
        assertEquals(original, pedido.getDireccionEnvio());
    }

    @Test
    @DisplayName("No se puede deshacer comando después de enviar el pedido")
    void noSePuedeDeshacerTrasEnviar() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        servicio.aplicarDescuento(pedido, new BigDecimal("10"));

        // Avanzar el pedido hasta Enviado
        pedido.pagar();
        pedido.preparar();
        servicio.enviarPedido(pedido);

        assertThrows(co.uniajc.logistics.core.exception.ComandoException.class,
                servicio::deshacerUltimoComando,
                "No se puede deshacer tras enviar");
    }

    @Test
    @DisplayName("Pedido rechazado por la cadena registra el motivo exacto")
    void pedidoRechazado_registraMotivo() {
        Pedido pedido = DatosDePrueba.pedidoSinCobertura();
        var resultado = servicio.procesarPedido(pedido);

        assertFalse(resultado.isValido());
        assertTrue(servicio.buscarPedido(pedido.getId()).isEmpty(),
                "Un pedido rechazado no debe quedar registrado como aceptado");
        assertEquals("ValidadorDeCobertura", resultado.getNombreValidador());
        assertNotNull(resultado.getMotivo());
        assertTrue(resultado.getMotivo().contains("Antártida"));
    }

    @Test
    @DisplayName("Repository almacena y recupera pedidos")
    void repository_almacenaYRecupera() {
        Pedido pedido = servicio.crearPedido(
                DatosDePrueba.clienteConHistorial(),
                java.util.List.of(new co.uniajc.logistics.core.dominio.LineaPedido(DatosDePrueba.mouse(), 1)),
                DatosDePrueba.direccionSudamerica(),
                new co.uniajc.logistics.core.envio.EnvioEstandar()
        );

        assertTrue(servicio.buscarPedido(pedido.getId()).isEmpty(),
                "El pedido aún no se registra antes de validarlo");
        assertTrue(servicio.procesarPedido(pedido).isValido());
        assertTrue(servicio.buscarPedido(pedido.getId()).isPresent());
        assertEquals(1, servicio.listarPedidos().size());
    }
}
