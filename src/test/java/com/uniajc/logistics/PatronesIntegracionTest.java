package com.uniajc.logistics;
import com.uniajc.logistics.dominio.*;
import com.uniajc.logistics.envio.*;
import com.uniajc.logistics.eventos.*;
import com.uniajc.logistics.estado.*;
import com.uniajc.logistics.exception.*;
import com.uniajc.logistics.comandos.*;
import com.uniajc.logistics.validacion.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class PatronesIntegracionTest {
    private Pedido pedido(EstrategiaEnvio e, BusEventos bus) {
        return new Pedido(new Cliente("Ana","ana@correo.com",true),List.of(new Producto("Mouse",2,50000,0.5)),
            "Calle 1","cali",e,bus);
    }
    @Test void stockDisponiblePermiteValidacion() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos());
        assertDoesNotThrow(()->new ValidadorDeStock(Map.of("Mouse",5)).validar(p));
    }
    @Test void stockInsuficienteRechaza() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos());
        assertThrows(ReglaNegocioException.class,()->new ValidadorDeStock(Map.of("Mouse",1)).validar(p));
    }
    @Test void fraudeRechazaClienteSinHistorial() {
        Pedido p=new Pedido(new Cliente("Luis","l@correo.com",false),List.of(new Producto("Portátil",1,6000000,2)),
            "Calle 1","cali",new EnvioEstandar(),new BusEventos());
        assertThrows(ReglaNegocioException.class,()->new ValidadorDeFraude(5000000).validar(p));
    }
    @Test void coberturaRechazaZonaDesconocida() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos());
        assertThrows(ReglaNegocioException.class,()->new ValidadorDeCobertura(Set.of("bogota")).validar(p));
    }
    @Test void noPuedePrepararAntesDePagar() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos());
        assertThrows(ReglaNegocioException.class,p::preparar);
    }
    @Test void noPuedeCancelarDespuesDeEnviar() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos()); p.pagar();p.preparar();p.enviar();
        assertThrows(ReglaNegocioException.class,p::cancelar);
    }
    @Test void cambioEstrategiaRecalculaCosto() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos()); double antes=p.costoEnvio();
        p.seleccionarEnvio(new EnvioExpress()); assertTrue(p.costoEnvio()>antes);
    }
    @Test void bodegaSoloSeActivaConPago() {
        BusEventos bus=new BusEventos(); List<EventoEstadoPedido> pagos=new ArrayList<>();
        bus.suscribir(e->{if("Pagado".equals(e.estadoNuevo()))pagos.add(e);});
        Pedido p=pedido(new EnvioEstandar(),bus); p.pagar();p.preparar();
        assertEquals(1,pagos.size()); assertEquals("Pagado",pagos.get(0).estadoNuevo());
    }
    @Test void estrategiaNuevaSeAgregaSinCambiarPedido() {
        Pedido p=pedido(new EnvioDron(),new BusEventos());
        assertEquals("Dron",p.estrategia().nombre()); assertTrue(p.costoEnvio()>0);
    }
    @Test void comandoDescuentoSePuedeDeshacer() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos()); double antes=p.total();
        AplicarDescuentoCommand c=new AplicarDescuentoCommand(p,10);c.execute();
        assertTrue(p.total()<antes);c.undo();assertEquals(antes,p.total(),0.001);
    }
    @Test void comandoDireccionSePuedeDeshacer() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos()); String antes=p.direccion();
        CambiarDireccionCommand c=new CambiarDireccionCommand(p,"Nueva 123");c.execute();c.undo();
        assertEquals(antes,p.direccion());
    }
    @Test void undoBloqueadoDespuesDeEnviar() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos()); AplicarDescuentoCommand c=new AplicarDescuentoCommand(p,10);c.execute();
        p.pagar();p.preparar();p.enviar();assertThrows(ReglaNegocioException.class,c::undo);
    }
    @Test void entregadoEsTerminal() {
        Pedido p=pedido(new EnvioEstandar(),new BusEventos());p.pagar();p.preparar();p.enviar();p.entregar();
        assertThrows(ReglaNegocioException.class,p::cancelar);
    }
}
