package co.uniajc.logistics.core.dominio;

import co.uniajc.logistics.core.envio.EstrategiaEnvio;
import co.uniajc.logistics.core.estado.EstadoPedido;
import co.uniajc.logistics.core.estado.PendienteEstado;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad agregada raíz: representa un pedido de comercio electrónico.
 *
 * <p>El pedido centraliza la colaboración de los cinco patrones de diseño:</p>
 * <ul>
 *   <li><b>State</b>: delega el comportamiento según el estado actual en {@link EstadoPedido}.</li>
 *   <li><b>Strategy</b>: delega el cálculo del costo de envío en {@link EstrategiaEnvio}.</li>
 *   <li><b>Chain of Responsibility</b>: su validación es orquestada externamente por la cadena.</li>
 *   <li><b>Observer</b>: publica eventos de transición mediante el publicador de eventos.</li>
 *   <li><b>Command</b>: recibe operaciones administrativas reversibles (descuento, dirección).</li>
 * </ul>
 *
 * <p>La clase no contiene {@code switch} ni cadenas de {@code if/else} para decidir el
 * comportamiento según el estado: delega en el objeto {@code EstadoPedido} actual
 * (patrón State polymorphic dispatch).</p>
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final List<LineaPedido> lineas;
    private Direccion direccionEnvio;
    private EstrategiaEnvio estrategiaEnvio;
    private BigDecimal porcentajeDescuento;
    private EstadoPedido estado;
    private final LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaTransicion;

    public Pedido(Cliente cliente, List<LineaPedido> lineas,
                  Direccion direccionEnvio, EstrategiaEnvio estrategiaEnvio) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos una línea");
        }
        if (direccionEnvio == null) {
            throw new IllegalArgumentException("La dirección de envío es obligatoria");
        }
        if (estrategiaEnvio == null) {
            throw new IllegalArgumentException("La estrategia de envío es obligatoria");
        }
        this.id = "PED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.cliente = cliente;
        this.lineas = new ArrayList<>(lineas);
        this.direccionEnvio = direccionEnvio;
        this.estrategiaEnvio = estrategiaEnvio;
        this.porcentajeDescuento = BigDecimal.ZERO;
        this.estado = new PendienteEstado();
        this.fechaCreacion = LocalDateTime.now();
        this.fechaUltimaTransicion = this.fechaCreacion;
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<LineaPedido> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    public Direccion getDireccionEnvio() {
        return direccionEnvio;
    }

    /**
     * Reemplaza la dirección de envío. Método utilizado por {@code CambiarDireccionCommand}.
     * No contiene lógica de estado: el control de si la operación es permitida
     * lo ejercen los comandos y los estados.
     */
    public void setDireccionEnvio(Direccion direccionEnvio) {
        if (direccionEnvio == null) {
            throw new IllegalArgumentException("La dirección de envío no puede ser nula");
        }
        this.direccionEnvio = direccionEnvio;
    }

    public EstrategiaEnvio getEstrategiaEnvio() {
        return estrategiaEnvio;
    }

    /**
     * Reemplaza la estrategia de envío. Método utilizado por la capa de servicio
     * cuando el cliente cambia la modalidad antes del pago.
     */
    public void setEstrategiaEnvio(EstrategiaEnvio estrategiaEnvio) {
        if (estrategiaEnvio == null) {
            throw new IllegalArgumentException("La estrategia de envío no puede ser nula");
        }
        this.estrategiaEnvio = estrategiaEnvio;
    }

    public BigDecimal getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    /**
     * Aplica un porcentaje de descuento (0-100). Utilizado por {@code AplicarDescuentoCommand}.
     */
    public void setPorcentajeDescuento(BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() < 0 || porcentaje.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100");
        }
        this.porcentajeDescuento = porcentaje;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    /**
     * Reemplaza el estado interno del pedido. Método utilizado exclusivamente por
     * las clases de estado concretas durante una transición legítima.
     */
    public void setEstado(EstadoPedido estado) {
        this.estado = Objects.requireNonNull(estado, "El estado no puede ser nulo");
        this.fechaUltimaTransicion = LocalDateTime.now();
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaUltimaTransicion() {
        return fechaUltimaTransicion;
    }

    // ====================== Cálculos monetarios ======================

    /**
     * Subtotal del pedido: suma de los subtotales de las líneas.
     */
    public BigDecimal getSubtotal() {
        return lineas.stream()
                .map(LineaPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Peso total del pedido en kg.
     */
    public BigDecimal getPesoTotalKg() {
        return lineas.stream()
                .map(LineaPedido::getPesoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Monto del descuento aplicado sobre el subtotal.
     */
    public BigDecimal getMontoDescuento() {
        return getSubtotal()
                .multiply(porcentajeDescuento)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Costo de envío calculado por la estrategia actual (patrón Strategy).
     */
    public BigDecimal getCostoEnvio() {
        return estrategiaEnvio.calcularCosto(this);
    }

    /**
     * Total a pagar: subtotal − descuento + envío.
     */
    public BigDecimal getTotal() {
        return getSubtotal()
                .subtract(getMontoDescuento())
                .add(getCostoEnvio());
    }

    // ====================== Delegación de transiciones (patrón State) ======================

    /**
     * Delega el pago al estado actual. El estado decide si la transición es válida.
     */
    public void pagar() {
        estado.pagar(this);
    }

    public void preparar() {
        estado.preparar(this);
    }

    public void enviar() {
        estado.enviar(this);
    }

    public void entregar() {
        estado.entregar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    @Override
    public String toString() {
        return "Pedido{" + id + " | cliente=" + cliente.getNombre()
                + " | estado=" + estado.getNombre()
                + " | total=$" + getTotal() + "}";
    }
}
