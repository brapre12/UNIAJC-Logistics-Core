package co.uniajc.logistics.core.app;

import co.uniajc.logistics.core.dominio.Cliente;
import co.uniajc.logistics.core.dominio.Direccion;
import co.uniajc.logistics.core.dominio.LineaPedido;
import co.uniajc.logistics.core.dominio.Pedido;
import co.uniajc.logistics.core.dominio.Producto;
import co.uniajc.logistics.core.envio.EstrategiaEnvio;
import co.uniajc.logistics.core.envio.CatalogoEstrategiasEnvio;
import co.uniajc.logistics.core.eventos.AuditoriaLogger;
import co.uniajc.logistics.core.eventos.BodegaListener;
import co.uniajc.logistics.core.eventos.ClienteNotificador;
import co.uniajc.logistics.core.eventos.PublicadorEventos;
import co.uniajc.logistics.core.repository.PedidoRepositoryEnMemoria;
import co.uniajc.logistics.core.servicio.ServicioPedidos;
import co.uniajc.logistics.core.validacion.CadenaValidacion;
import co.uniajc.logistics.core.validacion.ResultadoValidacion;
import co.uniajc.logistics.core.validacion.ValidadorDeCobertura;
import co.uniajc.logistics.core.validacion.ValidadorDeFraude;
import co.uniajc.logistics.core.validacion.ValidadorDeStock;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

/**
 * Clica principal (CLI) del sistema UNIAJC Logistics Core.
 *
 * <p>Configura la infraestructura (cadena de validación, publicador de eventos,
 * repositorio) y ofrece un menú interactivo que demuestra el flujo completo
 * de un pedido integrando los cinco patrones de diseño.</p>
 *
 * <p>La interfaz está completamente separada de la lógica de negocio: solo
 * invoca métodos del {@link ServicioPedidos}.</p>
 */
public class Main {

    private static final Set<String> ZONAS_CUBIERTAS = Set.of(
            "Norteamérica", "Centroamérica", "Sudamérica", "Europa", "Asia"
    );

    private static final BigDecimal UMBRAL_FRAUDE = new BigDecimal("2000000");

    private final ServicioPedidos servicio;
    private final Scanner scanner;

    // Catálogo de productos de demostración
    private final Producto laptop = new Producto("P001", "Laptop Dell", new BigDecimal("2500000"), new BigDecimal("2.5"), 10);
    private final Producto mouse = new Producto("P002", "Mouse Logitech", new BigDecimal("80000"), new BigDecimal("0.2"), 50);
    private final Producto teclado = new Producto("P003", "Teclado Mecánico", new BigDecimal("180000"), new BigDecimal("0.9"), 20);
    private final Producto monitor = new Producto("P004", "Monitor 27\"", new BigDecimal("1200000"), new BigDecimal("5.0"), 5);

    public Main() {
        CadenaValidacion cadena = new CadenaValidacion(
                new ValidadorDeStock(),
                new ValidadorDeFraude(UMBRAL_FRAUDE),
                new ValidadorDeCobertura(ZONAS_CUBIERTAS)
        );
        PublicadorEventos publicador = new PublicadorEventos();
        this.servicio = new ServicioPedidos(cadena, publicador, new PedidoRepositoryEnMemoria());
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        new Main().iniciar();
    }

    public void iniciar() {
        System.out.println("==========================================================");
        System.out.println("  UNIAJC LOGISTICS CORE — Prototipo de Pedidos");
        System.out.println("  Patrones: Chain of Responsibility · State · Strategy ·");
        System.out.println("            Observer · Command");
        System.out.println("==========================================================");
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String opcion = scanner.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> crearPedidoDemo();
                    case "2" -> listarPedidos();
                    case "3" -> consultarPedido();
                    case "4" -> procesarPedido();
                    case "5" -> cambiarEstrategia();
                    case "6" -> pagarPedido();
                    case "7" -> prepararPedido();
                    case "8" -> enviarPedido();
                    case "9" -> entregarPedido();
                    case "10" -> cancelarPedido();
                    case "11" -> aplicarDescuento();
                    case "12" -> cambiarDireccion();
                    case "13" -> deshacerComando();
                    case "14" -> verNotificaciones();
                    case "15" -> verAuditoria();
                    case "16" -> verHistorialComandos();
                    case "17" -> verBodega();
                    case "0" -> salir = true;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        System.out.println("¡Hasta pronto!");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("--- MENÚ PRINCIPAL ---");
        System.out.println(" 1. Crear pedido de demostración");
        System.out.println(" 2. Listar pedidos");
        System.out.println(" 3. Consultar pedido por ID");
        System.out.println(" 4. Procesar pedido (validar)");
        System.out.println(" 5. Cambiar estrategia de envío");
        System.out.println(" 6. Pagar pedido");
        System.out.println(" 7. Pasar a preparación");
        System.out.println(" 8. Enviar pedido");
        System.out.println(" 9. Entregar pedido");
        System.out.println("10. Cancelar pedido");
        System.out.println("11. Aplicar descuento");
        System.out.println("12. Cambiar dirección de envío");
        System.out.println("13. Deshacer último comando");
        System.out.println("14. Ver notificaciones enviadas");
        System.out.println("15. Ver auditoría de transiciones");
        System.out.println("16. Ver historial de comandos");
        System.out.println("17. Ver órdenes de bodega");
        System.out.println(" 0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    // ====================== Operaciones de menú ======================

    private void crearPedidoDemo() {
        System.out.print("Nombre del cliente: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Email del cliente: ");
        String email = scanner.nextLine().trim();
        System.out.print("¿Tiene historial previo? (s/n): ");
        boolean historial = scanner.nextLine().trim().equalsIgnoreCase("s");
        System.out.print("Zona geográfica (Norteamérica/Centroamérica/Sudamérica/Europa/Asia): ");
        String zona = scanner.nextLine().trim();
        System.out.print("Ciudad: ");
        String ciudad = scanner.nextLine().trim();
        System.out.print("País: ");
        String pais = scanner.nextLine().trim();
        System.out.print("Calle: ");
        String calle = scanner.nextLine().trim();

        Direccion direccion = new Direccion(calle, ciudad, pais, zona);
        Cliente cliente = new Cliente("C" + System.currentTimeMillis() % 10000, nombre, email, historial, direccion);

        System.out.println("Productos disponibles:");
        System.out.println("  1. " + laptop);
        System.out.println("  2. " + mouse);
        System.out.println("  3. " + teclado);
        System.out.println("  4. " + monitor);
        System.out.print("Seleccione producto (1-4): ");
        int prodIdx = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Cantidad: ");
        int cantidad = Integer.parseInt(scanner.nextLine().trim());

        Producto producto = switch (prodIdx) {
            case 1 -> laptop;
            case 2 -> mouse;
            case 3 -> teclado;
            case 4 -> monitor;
            default -> throw new IllegalArgumentException("Producto inexistente");
        };
        LineaPedido linea = new LineaPedido(producto, cantidad);

        System.out.println("Modalidad de envío:");
        System.out.println("  1. Estándar");
        System.out.println("  2. Express");
        System.out.println("  3. Internacional");
        System.out.println("  4. Dron (OCP demo)");
        System.out.print("Seleccione (1-4): ");
        int envioIdx = Integer.parseInt(scanner.nextLine().trim());

        if (envioIdx < 1 || envioIdx > CatalogoEstrategiasEnvio.modalidades().size()) {
            throw new IllegalArgumentException("Modalidad inexistente");
        }
        EstrategiaEnvio estrategia = CatalogoEstrategiasEnvio.crear(
                CatalogoEstrategiasEnvio.modalidades().get(envioIdx - 1));

        Pedido pedido = servicio.crearPedido(cliente, List.of(linea), direccion, estrategia);
        ResultadoValidacion resultado = servicio.procesarPedido(pedido);
        if (!resultado.isValido()) {
            System.out.println("Pedido rechazado: " + resultado);
            System.out.println("No fue registrado en el sistema.");
            return;
        }
        System.out.println("Pedido creado y validado: " + pedido.getId());
        System.out.println("  Subtotal: $" + pedido.getSubtotal());
        System.out.println("  Envío (" + estrategia.getNombre() + "): $" + pedido.getCostoEnvio());
        System.out.println("  Total:    $" + pedido.getTotal());
    }

    private void listarPedidos() {
        List<Pedido> pedidos = servicio.listarPedidos();
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados.");
            return;
        }
        pedidos.forEach(p -> System.out.println(" - " + p));
    }

    private void consultarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        System.out.println("ID:           " + p.getId());
        System.out.println("Cliente:      " + p.getCliente());
        System.out.println("Estado:       " + p.getEstado().getNombre());
        System.out.println("Dirección:    " + p.getDireccionEnvio());
        System.out.println("Envío:        " + p.getEstrategiaEnvio().getNombre());
        System.out.println("Líneas:");
        p.getLineas().forEach(l -> System.out.println("   - " + l));
        System.out.println("Subtotal:     $" + p.getSubtotal());
        System.out.println("Descuento:    " + p.getPorcentajeDescuento() + "% (-$" + p.getMontoDescuento() + ")");
        System.out.println("Costo envío:  $" + p.getCostoEnvio());
        System.out.println("TOTAL:        $" + p.getTotal());
    }

    private void procesarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        ResultadoValidacion r = servicio.procesarPedido(p);
        System.out.println("Resultado: " + r);
    }

    private void cambiarEstrategia() {
        Pedido p = pedirPedido();
        if (p == null) return;
        System.out.println("Nueva modalidad: 1) Estándar 2) Express 3) Internacional 4) Dron");
        int idx = Integer.parseInt(scanner.nextLine().trim());
        if (idx < 1 || idx > CatalogoEstrategiasEnvio.modalidades().size()) {
            throw new IllegalArgumentException("Modalidad inexistente");
        }
        EstrategiaEnvio nueva = CatalogoEstrategiasEnvio.crear(
                CatalogoEstrategiasEnvio.modalidades().get(idx - 1));
        BigDecimal totalAntes = p.getTotal();
        servicio.cambiarEstrategiaEnvio(p, nueva);
        System.out.println("Estrategia cambiada a: " + nueva.getNombre());
        System.out.println("Total antes: $" + totalAntes + " | Total ahora: $" + p.getTotal());
    }

    private void pagarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        servicio.pagarPedido(p);
        System.out.println("Pedido pagado. Estado actual: " + p.getEstado().getNombre());
    }

    private void prepararPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        servicio.prepararPedido(p);
        System.out.println("Pedido en preparación. Estado actual: " + p.getEstado().getNombre());
    }

    private void enviarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        servicio.enviarPedido(p);
        System.out.println("Pedido enviado. Estado actual: " + p.getEstado().getNombre());
    }

    private void entregarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        servicio.entregarPedido(p);
        System.out.println("Pedido entregado. Estado actual: " + p.getEstado().getNombre());
    }

    private void cancelarPedido() {
        Pedido p = pedirPedido();
        if (p == null) return;
        servicio.cancelarPedido(p);
        System.out.println("Pedido cancelado. Estado actual: " + p.getEstado().getNombre());
    }

    private void aplicarDescuento() {
        Pedido p = pedirPedido();
        if (p == null) return;
        System.out.print("Porcentaje de descuento (0-100): ");
        BigDecimal pct = new BigDecimal(scanner.nextLine().trim());
        BigDecimal totalAntes = p.getTotal();
        servicio.aplicarDescuento(p, pct);
        System.out.println("Descuento aplicado. Total antes: $" + totalAntes + " | ahora: $" + p.getTotal());
    }

    private void cambiarDireccion() {
        Pedido p = pedirPedido();
        if (p == null) return;
        System.out.print("Nueva zona: ");
        String zona = scanner.nextLine().trim();
        System.out.print("Nueva ciudad: ");
        String ciudad = scanner.nextLine().trim();
        System.out.print("Nuevo país: ");
        String pais = scanner.nextLine().trim();
        System.out.print("Nueva calle: ");
        String calle = scanner.nextLine().trim();
        Direccion nueva = new Direccion(calle, ciudad, pais, zona);
        servicio.cambiarDireccion(p, nueva);
        System.out.println("Dirección actualizada: " + p.getDireccionEnvio());
    }

    private void deshacerComando() {
        servicio.deshacerUltimoComando();
        System.out.println("Último comando deshecho correctamente.");
    }

    private void verNotificaciones() {
        ClienteNotificador n = servicio.getClienteNotificador();
        if (n.getNotificacionesEnviadas().isEmpty()) {
            System.out.println("No hay notificaciones enviadas.");
            return;
        }
        n.getNotificacionesEnviadas().forEach(System.out::println);
    }

    private void verAuditoria() {
        AuditoriaLogger a = servicio.getAuditoriaLogger();
        if (a.getHistorial().isEmpty()) {
            System.out.println("No hay registros de auditoría.");
            return;
        }
        a.getHistorial().forEach(r -> System.out.println(" - " + r));
    }

    private void verHistorialComandos() {
        List<String> h = servicio.getHistorialComandos();
        if (h.isEmpty()) {
            System.out.println("No hay comandos en el historial.");
            return;
        }
        h.forEach(System.out::println);
    }

    private void verBodega() {
        BodegaListener b = servicio.getBodegaListener();
        if (b.getOrdenesAlistamiento().isEmpty()) {
            System.out.println("Bodega no ha generado órdenes de alistamiento.");
            return;
        }
        b.getOrdenesAlistamiento().forEach(System.out::println);
    }

    private Pedido pedirPedido() {
        System.out.print("ID del pedido: ");
        String id = scanner.nextLine().trim();
        Optional<Pedido> opt = servicio.buscarPedido(id);
        if (opt.isEmpty()) {
            System.out.println("No existe un pedido con ID " + id);
            return null;
        }
        return opt.get();
    }
}
