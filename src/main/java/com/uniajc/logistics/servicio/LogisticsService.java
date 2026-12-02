package com.uniajc.logistics.servicio;
import com.uniajc.logistics.dominio.*;
import com.uniajc.logistics.envio.*;
import com.uniajc.logistics.eventos.*;
import com.uniajc.logistics.validacion.*;
import com.uniajc.logistics.repository.*;
import java.util.*;
public class LogisticsService {
    private final ValidadorPedido cadena; private final PedidoRepository repository;
    private final BusEventos bus; private final ClienteNotificador notificador;
    private final BodegaListener bodega; private final AuditoriaLogger auditoria;
    public LogisticsService(PedidoRepository repository) {
        this.repository=repository; bus=new BusEventos();
        notificador=new ClienteNotificador(); bodega=new BodegaListener(); auditoria=new AuditoriaLogger();
        bus.suscribir(notificador); bus.suscribir(auditoria);
        // Suscripción específica: BodegaListener recibe exclusivamente eventos Pagado.
        bus.suscribirEstadoNuevo("Pagado", bodega);
        cadena=new ValidadorDeStock(Map.of("Portátil",20,"Mouse",100,"Teclado",60,"Monitor",15))
            .siguiente(new ValidadorDeFraude(5000000))
            .siguiente(new ValidadorDeCobertura(Set.of("candelaria","cali","palmira","jamundi","bogota")));
    }
    public Pedido crearPedido(String nombre,String correo,boolean historial,String direccion,String zona,
                              String producto,int cantidad,double precio,double peso,EstrategiaEnvio envio) {
        Pedido p=new Pedido(new Cliente(nombre,correo,historial),
            List.of(new Producto(producto,cantidad,precio,peso)),direccion,zona,envio,bus);
        cadena.validar(p); repository.guardar(p); return p;
    }
    public void guardar(Pedido p){repository.guardar(p);}
    public List<String> pedidos(){return repository.listarResumenes();}
    public List<String> notificaciones(){return notificador.mensajes();}
    public List<String> ordenesBodega(){return bodega.ordenes();}
    public List<EventoEstadoPedido> auditoria(){return auditoria.historial();}
}
