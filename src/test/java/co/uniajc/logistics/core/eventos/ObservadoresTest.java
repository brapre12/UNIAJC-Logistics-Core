package co.uniajc.logistics.core.eventos;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del patrón Observer.
 *
 * <p>Verifican que:</p>
 * <ul>
 *   <li>Los observadores reaccionan correctamente a las transiciones.</li>
 *   <li>{@code BodegaListener} SOLO reacciona al evento de pago (suscripción tipada).</li>
 *   <li>La incorporación de nuevos observadores no rompe a los existentes.</li>
 * </ul>
 */
class ObservadoresTest {

    private PublicadorEventos publicador;
    private ClienteNotificador clienteNotificador;
    private BodegaListener bodegaListener;
    private AuditoriaLogger auditoriaLogger;

    @BeforeEach
    void configurar() {
        publicador = new PublicadorEventos();
        clienteNotificador = new ClienteNotificador();
        bodegaListener = new BodegaListener();
        auditoriaLogger = new AuditoriaLogger();

        // Suscripciones tipadas
        publicador.suscribir(EventoPedido.class, clienteNotificador);
        publicador.suscribir(EventoPedido.class, auditoriaLogger);
        publicador.suscribir(EventoPedidoPagado.class, bodegaListener);
    }

    @Test
    @DisplayName("7. BodegaListener solo reacciona al evento de pago (suscripción tipada)")
    void bodegaListener_soloReaccionaAPago() {
        Pedido pedido = DatosDePrueba.pedidoValido();

        // Publicamos todos los eventos del ciclo de vida del pedido
        publicador.publicar(new EventoPedidoPagado(pedido, "Pendiente"));
        publicador.publicar(new EventoPedidoEnPreparacion(pedido, "Pagado"));
        publicador.publicar(new EventoPedidoEnviado(pedido, "EnPreparacion"));
        publicador.publicar(new EventoPedidoEntregado(pedido, "Enviado"));

        // BodegaListener debe tener UNA sola orden de alistamiento (la del pago)
        assertEquals(1, bodegaListener.getOrdenesAlistamiento().size(),
                "BodegaListener debe reaccionar únicamente al evento de pago, sin condicionales internos");
        assertTrue(bodegaListener.getOrdenesAlistamiento().get(0).contains(pedido.getId()));
    }

    @Test
    @DisplayName("ClienteNotificador y AuditoriaLogger reciben TODOS los eventos")
    void observadoresGenerales_recibenTodosLosEventos() {
        Pedido pedido = DatosDePrueba.pedidoValido();

        publicador.publicar(new EventoPedidoPagado(pedido, "Pendiente"));
        publicador.publicar(new EventoPedidoEnPreparacion(pedido, "Pagado"));
        publicador.publicar(new EventoPedidoEnviado(pedido, "EnPreparacion"));
        publicador.publicar(new EventoPedidoEntregado(pedido, "Enviado"));
        publicador.publicar(new EventoPedidoCancelado(pedido, "Pendiente"));

        assertEquals(5, clienteNotificador.getNotificacionesEnviadas().size());
        assertEquals(5, auditoriaLogger.getHistorial().size());
    }

    @Test
    @DisplayName("AuditoriaLogger registra estado anterior y nuevo correctamente")
    void auditoria_registraTransicionConEstadoAnteriorYNuevo() {
        Pedido pedido = DatosDePrueba.pedidoValido();

        publicador.publicar(new EventoPedidoPagado(pedido, "Pendiente"));

        AuditoriaLogger.RegistroAuditoria registro = auditoriaLogger.getHistorial().get(0);
        assertEquals(pedido.getId(), registro.getPedidoId());
        assertEquals("Pendiente", registro.getEstadoAnterior());
        assertEquals("Pagado", registro.getEstadoNuevo());
        assertNotNull(registro.getTimestamp());
    }

    @Test
    @DisplayName("ClienteNotificador personaliza el mensaje con datos del cliente")
    void clienteNotificador_personalizaMensaje() {
        Pedido pedido = DatosDePrueba.pedidoValido();

        publicador.publicar(new EventoPedidoPagado(pedido, "Pendiente"));

        String notificacion = clienteNotificador.getNotificacionesEnviadas().get(0);
        assertTrue(notificacion.contains(pedido.getCliente().getEmail()),
                "La notificación debe contener el email del cliente");
        assertTrue(notificacion.contains(pedido.getId()),
                "La notificación debe contener el ID del pedido");
        assertTrue(notificacion.contains("Pagado"),
                "La notificación debe mencionar el nuevo estado");
    }

    @Test
    @DisplayName("Incorporación de un nuevo observador no modifica a los existentes (OCP)")
    void nuevoObservador_noModificaExistentes() {
        // Observador adicional que cuenta eventos
        final int[] contador = {0};
        Observador<EventoPedidoPagado> contadorPago = e -> contador[0]++;

        publicador.suscribir(EventoPedidoPagado.class, contadorPago);

        Pedido pedido = DatosDePrueba.pedidoValido();
        publicador.publicar(new EventoPedidoPagado(pedido, "Pendiente"));

        // El nuevo observador y los existentes fueron notificados
        assertEquals(1, contador[0]);
        assertEquals(1, bodegaListener.getOrdenesAlistamiento().size());
        assertEquals(1, clienteNotificador.getNotificacionesEnviadas().size());
    }
}
