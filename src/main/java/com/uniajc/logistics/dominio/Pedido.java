package com.uniajc.logistics.dominio;
import com.uniajc.logistics.estado.*;
import com.uniajc.logistics.envio.*;
import com.uniajc.logistics.eventos.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
public class Pedido {
    private static final AtomicLong SECUENCIA = new AtomicLong(1000);
    private final long id = SECUENCIA.getAndIncrement();
    private final Cliente cliente; private final List<Producto> productos;
    private String direccion, zonaDestino; private EstadoPedido estado = new Pendiente();
    private EstrategiaEnvio estrategia; private double descuentoPorcentaje;
    private final BusEventos bus;
    public Pedido(Cliente cliente, List<Producto> productos, String direccion, String zona, EstrategiaEnvio estrategia, BusEventos bus) {
        this.cliente=Objects.requireNonNull(cliente); this.productos=new ArrayList<>(productos);
        if (productos.isEmpty()) throw new IllegalArgumentException("El pedido debe tener productos");
        this.direccion=direccion; this.zonaDestino=zona; this.estrategia=Objects.requireNonNull(estrategia); this.bus=Objects.requireNonNull(bus);
    }
    public long id(){return id;} public Cliente cliente(){return cliente;} public List<Producto> productos(){return List.copyOf(productos);}
    public String direccion(){return direccion;} public String zonaDestino(){return zonaDestino;}
    public String estado(){return estado.nombre();} public EstrategiaEnvio estrategia(){return estrategia;}
    public double subtotal(){return productos.stream().mapToDouble(Producto::subtotal).sum();}
    public double pesoTotal(){return productos.stream().mapToDouble(Producto::pesoTotal).sum();}
    public double costoEnvio(){return estrategia.calcular(this);}
    public double descuentoPorcentaje(){return descuentoPorcentaje;}
    public double total(){return Math.max(0, subtotal() * (1-descuentoPorcentaje/100) + costoEnvio());}
    public boolean estaEnviado(){return estado instanceof Enviado || estado instanceof Entregado;}
    public boolean estaPagado(){return !(estado instanceof Pendiente);}
    public void seleccionarEnvio(EstrategiaEnvio e) {
        if (!(estado instanceof Pendiente)) throw new IllegalStateException("El envío solo se cambia antes del pago");
        estrategia=Objects.requireNonNull(e);
    }
    public void setDescuentoPorcentaje(double v){descuentoPorcentaje=v;}
    public void setDireccion(String v){direccion=v;}
    public void pagar(){transicionar(estado::pagar);}
    public void preparar(){transicionar(estado::preparar);}
    public void enviar(){transicionar(estado::enviar);}
    public void entregar(){transicionar(estado::entregar);}
    public void cancelar(){transicionar(estado::cancelar);}
    private void transicionar(java.util.function.Consumer<Pedido> accion) {
        String anterior=estado.nombre(); accion.accept(this);
        bus.publicar(new EventoEstadoPedido(id, anterior, estado.nombre(), LocalDateTime.now()));
    }
    public void cambiarEstadoInterno(EstadoPedido nuevo){estado=nuevo;}
}
