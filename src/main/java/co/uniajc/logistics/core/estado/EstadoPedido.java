package co.uniajc.logistics.core.estado;

import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;

/**
 * Interfaz común del patrón State para el ciclo de vida de un {@link Pedido}.
 *
 * <p>Cada estado concreto encapsula las reglas de transición válidas desde sí mismo.
 * Cuando una transición no está permitida, el estado lanza una
 * {@link co.uniajc.logistics.core.exception.TransicionEstadoException} controlada.</p>
 *
 * <p>El comportamiento dependiente del estado se resuelve mediante polimorfismo
 * (despacho dinámico de métodos) y NO mediante {@code switch} ni cadenas de
 * {@code if/else}, cumpliendo con el principio Abierto/Cerrado.</p>
 */
public interface EstadoPedido {

    /** Nombre legible del estado, útil para logs, UI y eventos. */
    String getNombre();

    /** Intenta transitar el pedido al estado Pagado. */
    void pagar(Pedido pedido);

    /** Intenta transitar el pedido al estado EnPreparacion. */
    void preparar(Pedido pedido);

    /** Intenta transitar el pedido al estado Enviado. */
    void enviar(Pedido pedido);

    /** Intenta transitar el pedido al estado Entregado. */
    void entregar(Pedido pedido);

    /** Intenta transitar el pedido al estado Cancelado. */
    void cancelar(Pedido pedido);

    /** Permite cambiar la estrategia de envío únicamente en estados que lo admiten. */
    void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio estrategia);

    /** Indica si este estado admite operaciones administrativas reversibles. */
    boolean permiteComandosAdministrativos();

    /** Valida una operación administrativa o lanza una excepción de dominio. */
    void validarComandoAdministrativo(Pedido pedido);
}
