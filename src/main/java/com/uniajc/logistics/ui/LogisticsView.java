package com.uniajc.logistics.ui;
import com.uniajc.logistics.dominio.Pedido;
import com.uniajc.logistics.envio.*;
import com.uniajc.logistics.servicio.LogisticsService;
import com.uniajc.logistics.comandos.*;
import com.uniajc.logistics.exception.ReglaNegocioException;
import javafx.geometry.*; import javafx.scene.*; import javafx.scene.control.*; import javafx.scene.layout.*; import javafx.scene.paint.Color; import javafx.stage.Stage;
import java.util.*;
public class LogisticsView {
    private final LogisticsService service; private final List<Pedido> sesion=new ArrayList<>();
    private final ListView<String> pedidos=new ListView<>();
    private final Label estado=new Label("Listo"), total=new Label("$0.00");
    private final ComboBox<String> envio=new ComboBox<>();
    private final HistorialComandos historial=new HistorialComandos();
    private Pedido seleccionado;
    public LogisticsView(LogisticsService service){this.service=service;}
    public void mostrar(Stage stage) {
        BorderPane root=new BorderPane(); root.setStyle("-fx-background-color:#f3f6fb;");
        Label titulo=new Label("UNIAJC Logistics Core"); titulo.setStyle("-fx-font-size:25px;-fx-font-weight:bold;-fx-text-fill:#10243a;");
        Label sub=new Label("Centro de operaciones · Gestión inteligente de pedidos");
        VBox header=new VBox(5,titulo,sub); header.setPadding(new Insets(22)); header.setStyle("-fx-background-color:white;");
        root.setTop(header);
        VBox left=new VBox(10,new Label("PEDIDOS REGISTRADOS"),pedidos); left.setPadding(new Insets(18)); left.setPrefWidth(300);
        pedidos.setPrefHeight(430); pedidos.getSelectionModel().selectedIndexProperty().addListener((o,a,b)->{
            if(b.intValue()>=0 && b.intValue()<sesion.size()){seleccionado=sesion.get(b.intValue()); actualizarDetalle();}
        });
        VBox form=crearFormulario();
        HBox content=new HBox(16,left,form); content.setPadding(new Insets(18)); root.setCenter(content);
        stage.setTitle("UNIAJC Logistics Core"); stage.setMinWidth(1050); stage.setMinHeight(720);
        stage.setScene(new Scene(root,1150,760)); stage.show();
        cargarPersistidos();
    }
    private VBox crearFormulario() {
        VBox box=new VBox(12); box.setPadding(new Insets(18)); box.setStyle("-fx-background-color:white;-fx-background-radius:12;");
        Label h=new Label("Crear y administrar pedido"); h.setStyle("-fx-font-size:19px;-fx-font-weight:bold;");
        TextField nombre=new TextField(); nombre.setPromptText("Nombre del cliente");
        TextField correo=new TextField(); correo.setPromptText("Correo electrónico");
        TextField direccion=new TextField(); direccion.setPromptText("Dirección de entrega");
        TextField zona=new TextField("cali"); zona.setPromptText("Zona: cali, palmira, candelaria...");
        ComboBox<String> producto=new ComboBox<>(); producto.getItems().addAll("Portátil","Mouse","Teclado","Monitor"); producto.setValue("Mouse");
        Spinner<Integer> cantidad=new Spinner<>(1,100,1); cantidad.setEditable(true);
        TextField precio=new TextField("50000"); precio.setPromptText("Precio unitario");
        envio.getItems().addAll("Estándar","Express","Internacional","Dron"); envio.setValue("Estándar");
        Button crear=new Button("＋ Registrar y validar pedido"); crear.setMaxWidth(Double.MAX_VALUE); crear.setStyle("-fx-background-color:#1769aa;-fx-text-fill:white;-fx-font-weight:bold;");
        crear.setOnAction(e->{try{
            EstrategiaEnvio estrategia=estrategia(envio.getValue());
            Pedido p=service.crearPedido(nombre.getText(),correo.getText(),false,direccion.getText(),zona.getText(),
                producto.getValue(),cantidad.getValue(),Double.parseDouble(precio.getText()),1.0,estrategia);
            sesion.add(p); seleccionado=p; refrescarLista(); actualizarDetalle(); mensaje("Pedido validado y registrado correctamente.");
        }catch(Exception ex){mensaje("No se pudo registrar: "+ex.getMessage());}});
        Label detalle=new Label("DETALLE DEL PEDIDO"); detalle.setStyle("-fx-font-weight:bold;-fx-text-fill:#526477;");
        Button cambiar=new Button("Aplicar modalidad seleccionada"); cambiar.setOnAction(e->accion(()->{
            seleccionado.seleccionarEnvio(estrategia(envio.getValue())); service.guardar(seleccionado); actualizarDetalle();
        }));
        Button pagar=new Button("Registrar pago"); pagar.setOnAction(e->accion(()->{seleccionado.pagar(); service.guardar(seleccionado); actualizarDetalle();}));
        Button preparar=new Button("Iniciar preparación"); preparar.setOnAction(e->accion(()->{seleccionado.preparar(); service.guardar(seleccionado); actualizarDetalle();}));
        Button enviar=new Button("Marcar como enviado"); enviar.setOnAction(e->accion(()->{seleccionado.enviar(); service.guardar(seleccionado); actualizarDetalle();}));
        Button entregar=new Button("Marcar como entregado"); entregar.setOnAction(e->accion(()->{seleccionado.entregar(); service.guardar(seleccionado); actualizarDetalle();}));
        Button cancelar=new Button("Cancelar pedido"); cancelar.setOnAction(e->accion(()->{seleccionado.cancelar(); service.guardar(seleccionado); actualizarDetalle();}));
        Button descuento=new Button("Aplicar descuento 10%"); descuento.setOnAction(e->accion(()->{historial.ejecutar(new AplicarDescuentoCommand(requerido(),10));service.guardar(seleccionado);actualizarDetalle();}));
        Button direccionNueva=new Button("Cambiar dirección (demo)"); direccionNueva.setOnAction(e->accion(()->{historial.ejecutar(new CambiarDireccionCommand(requerido(),requerido().direccion()+" - Actualizada"));service.guardar(seleccionado);actualizarDetalle();}));
        Button deshacer=new Button("Deshacer última operación"); deshacer.setOnAction(e->accion(()->{historial.deshacerUltimo();service.guardar(seleccionado);actualizarDetalle();}));
        Button auditoria=new Button("Actualizar notificaciones y auditoría"); auditoria.setOnAction(e->mostrarEventos());
        GridPane acciones=new GridPane(); acciones.setHgap(8); acciones.setVgap(8);
        Button[] bs={pagar,preparar,enviar,entregar,cancelar,descuento,direccionNueva,deshacer,auditoria};
        for(int i=0;i<bs.length;i++) acciones.add(bs[i],i%3,i/3);
        eventos.setPrefHeight(125);
        box.getChildren().addAll(h,etiqueta("Cliente"),nombre,correo,etiqueta("Entrega"),direccion,zona,
            etiqueta("Producto"),producto,cantidad,precio,etiqueta("Modalidad de envío"),envio,crear,detalle,cambiar,estado,total,acciones,new Label("Actividad"),eventos);
        return box;
    }
    private final ListView<String> eventos=new ListView<>();
    private Label etiqueta(String t){Label l=new Label(t);l.setStyle("-fx-font-weight:bold;-fx-text-fill:#526477;");return l;}
    private EstrategiaEnvio estrategia(String s){
        return Map.<String, java.util.function.Supplier<EstrategiaEnvio>>of(
            "Estándar", EnvioEstandar::new,
            "Express", EnvioExpress::new,
            "Internacional", () -> new EnvioInternacional(45000,12000),
            "Dron", EnvioDron::new
        ).getOrDefault(s, EnvioEstandar::new).get();
    }
    private Pedido requerido(){if(seleccionado==null)throw new ReglaNegocioException("Seleccione un pedido");return seleccionado;}
    private void accion(Runnable r){try{r.run();mensaje("Operación realizada correctamente.");}catch(Exception ex){mensaje("Operación no permitida: "+ex.getMessage());}}
    private void actualizarDetalle(){if(seleccionado==null)return;estado.setText("Pedido #"+seleccionado.id()+" · Estado: "+seleccionado.estado());total.setText("Subtotal: $"+fmt(seleccionado.subtotal())+" | Envío: $"+fmt(seleccionado.costoEnvio())+" | Total: $"+fmt(seleccionado.total()));}
    private String fmt(double v){return String.format(Locale.US,"%,.2f",v);}
    private void refrescarLista(){pedidos.getItems().clear();sesion.forEach(p->pedidos.getItems().add("#"+p.id()+" · "+p.cliente().nombre()+" · "+p.estado()));}
    private void cargarPersistidos(){try{service.pedidos().forEach(pedidos.getItems()::add);}catch(Exception e){mensaje(e.getMessage());}}
    private void mostrarEventos(){eventos.getItems().clear();service.notificaciones().forEach(eventos.getItems()::add);service.ordenesBodega().forEach(eventos.getItems()::add);service.auditoria().forEach(a->eventos.getItems().add(a.fecha()+" | "+a.estadoAnterior()+" → "+a.estadoNuevo()));}
    private void mensaje(String m){estado.setText(m);mostrarEventos();}
}
