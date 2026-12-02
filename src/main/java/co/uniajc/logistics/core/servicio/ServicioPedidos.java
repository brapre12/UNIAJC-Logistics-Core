package co.uniajc.logistics.core.servicio;

import co.uniajc.logistics.core.comandos.AplicarDescuentoCommand;
import co.uniajc.logistics.core.comandos.CambiarDireccionCommand;
import co.uniajc.logistics.core.comandos.Comando;
import co.uniajc.logistics.core.comandos.HistorialComandos;
import co.uniajc.logistics.core.dominio.Cliente;
import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;
import co.uniajc.logistics.core.estado.EnviadoEstado;
import co.uniajc.logistics.core.eventos.AuditoriaLogger;
import co.uniajc.logistics.core.eventos.BodegaListener;
import co.uniajc.logistics.core.eventos.ClienteNotificador;
import co.uniajc.logistics.core.eventos.EventoPedido;
import co.uniajc.logistics.core.eventos.EventoPedidoCancelado;
import co.uniajc.logistics.core.eventos.EventoPedidoEntregado;
import co.uniajc.logistics.core.eventos.EventoPedidoEnPreparacion;
import co.uniajc.logistics.core.eventos.EventoPedidoEnviado;
import co.uniajc.logistics.core.eventos.EventoPedidoPagado;
import co.uniajc.logistics.core.eventos.InventarioListener;
import co.uniajc.logistics.core.eventos.PublicadorEventos;
import co.uniajc.logistics.core.repository.PedidoRepository;
import co.uniajc.logistics.core.validacion.CadenaValidacion;
import co.uniajc.logistics.core.validacion.ResultadoValidacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio principal que orquesta la colaboración de los cinco patrones de diseño:
 * Chain of Responsibility, State, Strategy, Observer y Command.
 *
 * <p>Responsabilidades:</p>
 * <ul>
 *   <li>Crear pedidos y exponerlos vía {@link PedidoRepository}.</li>
 *   <li>Ejecutar la cadena de validación antes de aceptar un pedido.</li>
 *   <li>Delegar las transiciones de estado al patrón State.</li>
 *   <li>Publicar eventos a los observadores tras cada transición exitosa.</li>
 *   <li>Ejecutar y deshacer comandos administrativos mediante el historial.</li>
 *   <li>Permitir cambiar la estrategia de envío antes del pago (recalculando totales).</li>
 * </ul>
 *
 * <p>El servicio es la única clase que "conoce" todos los patrones al mismo tiempo;
 * cada patrón individual permanece desacoplado y reutilizable.</p>
 */
public class ServicioPedidos {

    private final CadenaValidacion cadenaValidacion;
    private final PublicadorEventos publicador;
    private final PedidoRepository repository;
    private final HistorialComandos historial;

    // Observadores expuestos para consulta desde la UI / tests
    private final ClienteNotificador clienteNotificador;
    private final BodegaListener bodegaListener;
    private final AuditoriaLogger auditoriaLogger;
    private final InventarioListener inventarioListener;

    public ServicioPedidos(CadenaValidacion cadenaValidacion,
                           PublicadorEventos publicador,
                           PedidoRepository repository) {
        this.cadenaValidacion = Objects.requireNonNull(cadenaValidacion);
        this.publicador = Objects.requireNonNull(publicador);
        this.repository = Objects.requireNonNull(repository);
        this.historial = new HistorialComandos();
        this.clienteNotificador = new ClienteNotificador();
        this.bodegaListener = new BodegaListener();
        this.auditoriaLogger = new AuditoriaLogger();
        this.inventarioListener = new InventarioListener();
        registrarObservadoresPorDefecto();
    }

    private void registrarObservadoresPorDefecto() {
        // ClienteNotificador y AuditoriaLogger reciben TODOS los eventos
        // (suscripción a la clase base EventoPedido).
        publicador.suscribir(EventoPedido.class, clienteNotificador);
        publicador.suscribir(EventoPedido.class, auditoriaLogger);
        // BodegaListener recibe SOLO eventos de pago: cero condicionales internos.
        publicador.suscribir(EventoPedidoPagado.class, bodegaListener);
        // El inventario se descuenta al confirmar la entrega al cliente.
        publicador.suscribir(EventoPedidoEntregado.class, inventarioListener);
    }

    // ====================== Operaciones de pedido ======================

    /**
     * Construye un pedido en estado Pendiente. Todavía no se registra como aceptado;
     * primero debe superar la cadena de validación mediante {@link #procesarPedido(Pedido)}.
     */
    public Pedido crearPedido(Cliente cliente, List<LineaPedido> lineas,
                              Direccion direccionEnvio, EstrategiaEnvio estrategiaEnvio) {
        return new Pedido(cliente, lineas, direccionEnvio, estrategiaEnvio);
    }

    /**
     * Ejecuta la cadena de validación y registra el pedido únicamente si es válido.
     * Un pedido rechazado conserva su motivo de rechazo, pero no ingresa al repositorio.
     *
     * @return Resultado con el detalle del éxito o del motivo de rechazo.
     */
    public ResultadoValidacion procesarPedido(Pedido pedido) {
        ResultadoValidacion resultado = cadenaValidacion.validar(pedido);
        if (resultado.isValido()) {
            repository.guardar(pedido);
        }
        return resultado;
    }

    /**
     * Cambia la estrategia de envío del pedido antes del pago.
     * El total se recalcula automáticamente (delegación polimórfica a la nueva estrategia).
     */
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio nuevaEstrategia) {
        pedido.getEstado().cambiarEstrategiaEnvio(pedido, nuevaEstrategia);
        // Si ya está registrado, el repositorio mantiene la misma referencia del pedido.
    }

    /**
     * Registra el pago del pedido: transición de estado + publicación de evento.
     */
    public void pagarPedido(Pedido pedido) {
        String estadoAnterior = pedido.getEstado().getNombre();
        pedido.pagar();
        publicador.publicar(new EventoPedidoPagado(pedido, estadoAnterior));
        repository.guardar(pedido);
    }

    /**
     * Pasa el pedido a preparación (solo válido desde Pagado).
     */
    public void prepararPedido(Pedido pedido) {
        String estadoAnterior = pedido.getEstado().getNombre();
        pedido.preparar();
        publicador.publicar(new EventoPedidoEnPreparacion(pedido, estadoAnterior));
        repository.guardar(pedido);
    }

    /**
     * Envía el pedido (solo válido desde EnPreparacion).
     * Al enviar, el historial de comandos se bloquea: ya no se pueden deshacer operaciones.
     */
    public void enviarPedido(Pedido pedido) {
        String estadoAnterior = pedido.getEstado().getNombre();
        pedido.enviar();
        publicador.publicar(new EventoPedidoEnviado(pedido, estadoAnterior));
        historial.bloquear();
        repository.guardar(pedido);
    }

    /**
     * Entrega el pedido (estado terminal).
     */
    public void entregarPedido(Pedido pedido) {
        String estadoAnterior = pedido.getEstado().getNombre();
        pedido.entregar();
        publicador.publicar(new EventoPedidoEntregado(pedido, estadoAnterior));
        repository.guardar(pedido);
    }

    /**
     * Cancela el pedido si el estado lo permite.
     */
    public void cancelarPedido(Pedido pedido) {
        String estadoAnterior = pedido.getEstado().getNombre();
        pedido.cancelar();
        publicador.publicar(new EventoPedidoCancelado(pedido, estadoAnterior));
        repository.guardar(pedido);
    }

    // ====================== Operaciones administrativas (Command) ======================

    /**
     * Aplica un descuento al pedido mediante el comando correspondiente.
     * El comando queda registrado en el historial y puede deshacerse.
     */
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        Comando comando = new AplicarDescuentoCommand(pedido, porcentaje);
        historial.ejecutar(comando);
        repository.guardar(pedido);
    }

    /**
     * Cambia la dirección de envío mediante el comando correspondiente.
     * El comando queda registrado en el historial y puede deshacerse.
     */
    public void cambiarDireccion(Pedido pedido, Direccion nuevaDireccion) {
        Comando comando = new CambiarDireccionCommand(pedido, nuevaDireccion);
        historial.ejecutar(comando);
        repository.guardar(pedido);
    }

    /**
     * Deshace el último comando ejecutado, si el pedido lo permite.
     */
    public void deshacerUltimoComando() {
        historial.deshacerUltimo();
    }

    // ====================== Consultas ======================

    public Optional<Pedido> buscarPedido(String id) {
        return repository.buscarPorId(id);
    }

    public List<Pedido> listarPedidos() {
        return repository.buscarTodos();
    }

    public ClienteNotificador getClienteNotificador() {
        return clienteNotificador;
    }

    public BodegaListener getBodegaListener() {
        return bodegaListener;
    }

    public AuditoriaLogger getAuditoriaLogger() {
        return auditoriaLogger;
    }

    public InventarioListener getInventarioListener() {
        return inventarioListener;
    }

    public List<String> getHistorialComandos() {
        return historial.getDescripciones();
    }

    public HistorialComandos getHistorial() {
        return historial;
    }

    public PublicadorEventos getPublicador() {
        return publicador;
    }
}
