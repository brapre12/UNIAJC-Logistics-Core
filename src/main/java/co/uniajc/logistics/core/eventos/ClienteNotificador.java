package co.uniajc.logistics.core.eventos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observador que simula el envío de notificaciones (email/push) al cliente
 * cada vez que su pedido cambia de estado.
 *
 * <p>Para recibir todos los tipos de transiciones, se suscribe a la clase base
 * {@link EventoPedido}. El publicador lo notificará ante cualquier evento concreto
 * porque todos heredan de ella.</p>
 *
 * <p>Mantiene una lista interna de notificaciones enviadas, útil para que la
 * interfaz y las pruebas puedan consultarlas.</p>
 */
public class ClienteNotificador implements Observador<EventoPedido> {

    private final List<String> notificacionesEnviadas;

    public ClienteNotificador() {
        this.notificacionesEnviadas = new ArrayList<>();
    }

    @Override
    public void manejar(EventoPedido evento) {
        String mensaje = String.format(
                "[NOTIFICACIÓN → %s] Hola %s, tu pedido %s ha cambiado al estado '%s'.",
                evento.getPedido().getCliente().getEmail(),
                evento.getPedido().getCliente().getNombre(),
                evento.getPedido().getId(),
                evento.getEstadoNuevo()
        );
        notificacionesEnviadas.add(mensaje);
    }

    public List<String> getNotificacionesEnviadas() {
        return Collections.unmodifiableList(notificacionesEnviadas);
    }
}
