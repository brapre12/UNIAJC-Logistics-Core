package co.uniajc.logistics.core.app;

import co.uniajc.logistics.core.dominio.*;
import co.uniajc.logistics.core.envio.*;
import co.uniajc.logistics.core.eventos.PublicadorEventos;
import co.uniajc.logistics.core.repository.PedidoRepositoryEnMemoria;
import co.uniajc.logistics.core.servicio.ServicioPedidos;
import co.uniajc.logistics.core.validacion.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

public class LogisticsDashboard extends Application {
    private final Set<String> zones = Set.of("Norteamérica", "Centroamérica", "Sudamérica", "Europa", "Asia");
    private final ServicioPedidos service;
    private final List<Producto> products = new ArrayList<>();
    private final TableView<Pedido> table = new TableView<>();
    private final javafx.collections.ObservableList<Pedido> visibleOrders = FXCollections.observableArrayList();
    private final Label totalOrders = metricValue(), pendingOrders = metricValue(), paidOrders = metricValue();
    private final Label shippedOrders = metricValue(), deliveredOrders = metricValue(), revenue = metricValue();
    private Label pageTitle;
    private VBox content;
    private String activePage = "Dashboard";
    private String currentUser = "Administrador";

    public LogisticsDashboard() {
        service = new ServicioPedidos(new CadenaValidacion(new ValidadorDeStock(), new ValidadorDeFraude(new BigDecimal("2000000")), new ValidadorDeCobertura(zones)), new PublicadorEventos(), new PedidoRepositoryEnMemoria());
        products.add(new Producto("P001", "Laptop Dell", new BigDecimal("2500000"), new BigDecimal("2.5"), 10));
        products.add(new Producto("P002", "Mouse Logitech", new BigDecimal("80000"), new BigDecimal("0.2"), 50));
        products.add(new Producto("P003", "Teclado Mecánico", new BigDecimal("180000"), new BigDecimal("0.9"), 20));
        products.add(new Producto("P004", "Monitor 27 pulgadas", new BigDecimal("1200000"), new BigDecimal("5.0"), 5));
    }
    @Override public void start(Stage stage) {
        showLogin(stage);
    }

    private void showLogin(Stage stage) {
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(410);
        card.setPadding(new Insets(34));
        card.getStyleClass().add("panel");
        Label mark = new Label("LC"); mark.getStyleClass().add("brand-mark");
        Label title = new Label("UNIAJC Logistics Core"); title.getStyleClass().add("page-title");
        Label subtitle = new Label("Inicia sesión para acceder al centro de operaciones"); subtitle.getStyleClass().add("subtitle");
        TextField username = new TextField(); username.setPromptText("Usuario"); username.setText("admin");
        PasswordField password = new PasswordField(); password.setPromptText("Contraseña");
        Label hint = new Label("Acceso de demostración: admin / Admin123*"); hint.getStyleClass().add("subtitle");
        Label error = new Label(); error.setStyle("-fx-text-fill: #dc2626;");
        Button login = new Button("Iniciar sesión"); login.getStyleClass().add("primary-button"); login.setMaxWidth(Double.MAX_VALUE);
        Runnable authenticate = () -> {
            if ("admin".equals(username.getText().trim()) && "Admin123*".equals(password.getText())) {
                currentUser = "Administrador";
                showDashboard(stage);
            } else {
                error.setText("Usuario o contraseña incorrectos.");
            }
        };
        login.setOnAction(e -> authenticate.run());
        password.setOnAction(e -> authenticate.run());
        card.getChildren().addAll(mark, title, subtitle, new Label("Usuario"), username,
                new Label("Contraseña"), password, hint, error, login);
        StackPane root = new StackPane(card); root.setPadding(new Insets(30)); root.getStyleClass().add("app-root");
        Scene scene = new Scene(root, 900, 650);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("UNIAJC Logistics Core · Acceso"); stage.setMinWidth(700); stage.setMinHeight(550);
        stage.setScene(scene); stage.show();
    }

    private void showDashboard(Stage stage) {
        BorderPane root = new BorderPane(); root.getStyleClass().add("app-root"); root.setLeft(sidebar());
        VBox main = new VBox(22); main.getStyleClass().add("main-area"); main.setPadding(new Insets(28,32,28,32));
        HBox top = new HBox(12); top.setAlignment(Pos.CENTER_LEFT);
        VBox headings = new VBox(4); pageTitle = new Label("Dashboard"); pageTitle.getStyleClass().add("page-title");
        Label subtitle = new Label("Resumen general de operaciones y pedidos"); subtitle.getStyleClass().add("subtitle"); headings.getChildren().addAll(pageTitle,subtitle);
        Region spacer = new Region(); HBox.setHgrow(spacer,Priority.ALWAYS);
        Button updateAll = new Button("↻  Actualizar datos");
        updateAll.getStyleClass().add("secondary-button");
        updateAll.setOnAction(e -> refreshCurrentPage());
        Button create = new Button("＋  Nuevo pedido"); create.getStyleClass().add("primary-button"); create.setOnAction(e -> showCreateDialog(stage));
        top.getChildren().addAll(headings,spacer,updateAll,create); main.getChildren().add(top);
        content = new VBox(20); main.getChildren().add(content); renderDashboard(); root.setCenter(main);
        Scene scene = new Scene(root, 1360, 850); scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("UNIAJC Logistics Core"); stage.setMinWidth(1120); stage.setMinHeight(760); stage.setScene(scene); stage.show(); refresh();
    }
    private VBox sidebar() {
        VBox side = new VBox(22); side.setPadding(new Insets(24,16,20,16)); side.setPrefWidth(238); side.getStyleClass().add("sidebar");
        HBox brand = new HBox(11); brand.setAlignment(Pos.CENTER_LEFT); Label mark = new Label("LC"); mark.getStyleClass().add("brand-mark");
        VBox name = new VBox(2); Label title = new Label("LOGISTICS CORE"); title.getStyleClass().add("brand-title"); Label small = new Label("UNIAJC · OPERACIONES"); small.getStyleClass().add("brand-sub"); name.getChildren().addAll(title,small); brand.getChildren().addAll(mark,name);
        Label menu = new Label("MENÚ PRINCIPAL"); menu.getStyleClass().add("nav-caption"); VBox nav = new VBox(7);
        for(String item: List.of("Dashboard","Pedidos","Inventario","Envíos","Actividad")) { Button b=new Button((switch(item){case "Dashboard"->"⌂";case "Pedidos"->"▣";case "Inventario"->"▤";case "Envíos"->"↗";default->"◷";})+"   "+item); b.getStyleClass().add("nav-button"); if(item.equals(activePage)) b.getStyleClass().add("nav-active"); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT); b.setOnAction(e->navigate(item)); nav.getChildren().add(b); }
        Region fill=new Region(); VBox.setVgrow(fill,Priority.ALWAYS); VBox user = new VBox(3); user.getStyleClass().add("user-card"); Label userName=new Label(currentUser); userName.getStyleClass().add("user-name"); Label role=new Label("Centro de operaciones"); role.getStyleClass().add("user-role"); user.getChildren().addAll(userName,role);
        side.getChildren().addAll(brand,menu,nav,fill,user); return side;
    }
    private void navigate(String page){ activePage=page; pageTitle.setText(page); if(page.equals("Dashboard"))renderDashboard(); else renderGeneric(page); refresh(); }
    /** Reconsulta el repositorio y reconstruye la vista activa para evitar que queden
     * tarjetas, filas o inventario mostrando datos anteriores. */
    private void refreshCurrentPage(){
        if (content == null) {
            refresh();
            return;
        }
        // Reconstruye la sección activa y vuelve a consultar el repositorio.
        // Así se actualizan tabla, indicadores, inventario y registro de actividad.
        if ("Dashboard".equals(activePage)) {
            renderDashboard();
        } else {
            renderGeneric(activePage);
        }
        refresh();
    }
    private void renderDashboard(){ content.getChildren().clear(); content.getChildren().add(metrics()); content.getChildren().add(orderPanel()); }
    private HBox metrics(){
        HBox cards=new HBox(10);
        cards.getChildren().addAll(
                metricCard("Pedidos",totalOrders,"▣","metric-blue"),
                metricCard("Pendientes",pendingOrders,"◷","metric-orange"),
                metricCard("Pagados",paidOrders,"$","metric-green"),
                metricCard("En tránsito",shippedOrders,"↗","metric-violet"),
                metricCard("Entregados",deliveredOrders,"✓","metric-blue"),
                metricCard("Valor total",revenue,"$","metric-green"));
        return cards;
    }
    private VBox metricCard(String title,Label value,String icon,String style){ VBox card=new VBox(12); card.getStyleClass().addAll("metric-card",style); HBox top=new HBox(8); Label ico=new Label(icon); ico.getStyleClass().add("metric-icon"); Label caption=new Label(title); caption.getStyleClass().add("metric-label"); top.getChildren().addAll(ico,caption); card.getChildren().addAll(top,value); HBox.setHgrow(card,Priority.ALWAYS); card.setPrefWidth(155); return card; }
    private VBox orderPanel(){ VBox panel=new VBox(15); panel.getStyleClass().add("panel"); HBox heading=new HBox(10); heading.setAlignment(Pos.CENTER_LEFT); Label title=new Label("Pedidos recientes"); title.getStyleClass().add("panel-title"); Region gap=new Region(); HBox.setHgrow(gap,Priority.ALWAYS); Button refreshButton=new Button("↻ Actualizar todo"); refreshButton.getStyleClass().add("secondary-button"); refreshButton.setOnAction(e->refreshCurrentPage()); heading.getChildren().addAll(title,gap,refreshButton); setupTable(); panel.getChildren().addAll(heading,table,actions()); return panel; }
    private void setupTable(){
        table.getColumns().clear();
        table.setItems(visibleOrders);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        if (!table.getStyleClass().contains("orders-table")) table.getStyleClass().add("orders-table");
        TableColumn<Pedido,String> id=new TableColumn<>("PEDIDO"); id.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getId()));
        TableColumn<Pedido,String> customer=new TableColumn<>("CLIENTE"); customer.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getCliente().getNombre()));
        TableColumn<Pedido,String> date=new TableColumn<>("FECHA"); date.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getFechaCreacion().toLocalDate().toString()));
        TableColumn<Pedido,String> shipment=new TableColumn<>("ENVÍO"); shipment.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getEstrategiaEnvio().getNombre()));
        TableColumn<Pedido,String> status=new TableColumn<>("ESTADO"); status.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getEstado().getNombre()));
        TableColumn<Pedido,String> discount=new TableColumn<>("DESCUENTO"); discount.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getPorcentajeDescuento().stripTrailingZeros().toPlainString()+"% ("+money(v.getValue().getMontoDescuento())+")"));
        TableColumn<Pedido,String> total=new TableColumn<>("TOTAL"); total.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(money(v.getValue().getTotal())));
        table.getColumns().addAll(id,customer,date,shipment,status,discount,total); table.setPrefHeight(420); table.setPlaceholder(new Label("Aún no hay pedidos. Crea tu primer pedido para comenzar."));
    }
    private HBox actions(){ HBox row=new HBox(8); row.setAlignment(Pos.CENTER_LEFT); for(String action:List.of("Validar","Pagar","Preparar","Enviar","Entregar","Cancelar","Descuento")){Button b=new Button(action); b.getStyleClass().add("action-button"); b.setOnAction(e->doAction(action)); row.getChildren().add(b);} return row; }
    private void renderGeneric(String page){ content.getChildren().clear(); if(page.equals("Pedidos")){ content.getChildren().addAll(metrics(),orderPanel()); return; } VBox panel=new VBox(14); panel.getStyleClass().add("panel"); HBox panelHeader=new HBox(10); panelHeader.setAlignment(Pos.CENTER_LEFT); Label title=new Label(page); title.getStyleClass().add("panel-title"); Region headerGap=new Region(); HBox.setHgrow(headerGap,Priority.ALWAYS); Button update=new Button("↻ Actualizar todo"); update.getStyleClass().add("secondary-button"); update.setOnAction(e->refreshCurrentPage()); panelHeader.getChildren().addAll(title,headerGap,update); Label msg=new Label(page.equals("Inventario")?"Catálogo disponible y existencias actuales.":page.equals("Envíos")?"Modalidades de envío utilizadas en la operación.":"Eventos, transiciones y notificaciones del sistema."); msg.getStyleClass().add("subtitle"); panel.getChildren().addAll(panelHeader,msg); if(page.equals("Inventario")){ for(Producto p:products){HBox row=new HBox(15); row.getStyleClass().add("inventory-row"); Label pname=new Label(p.getNombre()); Region gap=new Region(); HBox.setHgrow(gap,Priority.ALWAYS); Label price=new Label(money(p.getPrecio())); Label stock=new Label("Existencias: "+p.getStockDisponible()+ (p.getStockDisponible()==0?" · AGOTADO":p.getStockDisponible()<=5?" · STOCK BAJO":" · DISPONIBLE")); row.getChildren().addAll(pname,gap,price,stock); panel.getChildren().add(row); } } else if(page.equals("Envíos")){for(String s:List.of("Estándar · económico","Express · prioritario","Internacional · aduanas","Dron · última milla")){Label row=new Label("↗    "+s);row.getStyleClass().add("inventory-row");panel.getChildren().add(row);}} else { TextArea log=new TextArea(); log.setEditable(false); log.setPrefHeight(420); service.getAuditoriaLogger().getHistorial().forEach(r->log.appendText(r.getPedidoId()+"  |  "+r.getEstadoAnterior()+" → "+r.getEstadoNuevo()+"  |  "+r.getTimestamp()+"\n")); panel.getChildren().add(log); } content.getChildren().add(panel); }
    private void showCreateDialog(Stage owner){ Dialog<ButtonType> dialog=new Dialog<>(); dialog.initOwner(owner); dialog.setTitle("Crear pedido"); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL,new ButtonType("Crear pedido",ButtonBar.ButtonData.OK_DONE)); GridPane grid=new GridPane(); grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField name=new TextField(); name.setPromptText("Nombre completo"); TextField email=new TextField(); email.setPromptText("Correo electrónico"); TextField street=new TextField(); street.setPromptText("Dirección"); TextField city=new TextField(); city.setPromptText("Ciudad"); TextField country=new TextField("Colombia"); ComboBox<String> zone=new ComboBox<>(FXCollections.observableArrayList(zones)); zone.setValue("Sudamérica"); ComboBox<Producto> product=new ComboBox<>(FXCollections.observableArrayList(products)); product.setValue(products.get(0)); Spinner<Integer> qty=new Spinner<>(1,100,1); ComboBox<String> ship=new ComboBox<>(FXCollections.observableArrayList(CatalogoEstrategiasEnvio.modalidades())); ship.setValue("Estándar"); CheckBox history=new CheckBox("Cliente con historial previo");
        int r=0; addField(grid,r++,"Cliente",name); addField(grid,r++,"Email",email); addField(grid,r++,"Dirección",street); addField(grid,r++,"Ciudad",city); addField(grid,r++,"País",country); addField(grid,r++,"Zona",zone); addField(grid,r++,"Producto",product); addField(grid,r++,"Cantidad",qty); addField(grid,r++,"Modalidad",ship); grid.add(history,1,r++); dialog.getDialogPane().setContent(grid); dialog.getDialogPane().setPrefWidth(520);
        dialog.setResultConverter(btn->btn.getButtonData()==ButtonBar.ButtonData.OK_DONE?btn:null); dialog.showAndWait().ifPresent(btn->{try{ Direccion address=new Direccion(street.getText().trim(),city.getText().trim(),country.getText().trim(),zone.getValue()); Cliente c=new Cliente("C"+System.nanoTime(),name.getText().trim(),email.getText().trim(),history.isSelected(),address); LineaPedido line=new LineaPedido(product.getValue(),qty.getValue()); EstrategiaEnvio strategy=CatalogoEstrategiasEnvio.crear(ship.getValue()); Pedido p=service.crearPedido(c,List.of(line),address,strategy); var result=service.procesarPedido(p); if(!result.isValido()) alert("Pedido rechazado",result.toString()+"\nNo fue registrado en el sistema."); else alert("Pedido creado", "Pedido registrado y validado correctamente."); refreshCurrentPage(); }catch(Exception ex){alert("No se pudo crear el pedido",ex.getMessage());}});
    }
    private void addField(GridPane grid,int row,String label,javafx.scene.Node node){grid.add(new Label(label),0,row);grid.add(node,1,row);if(node instanceof Control c)c.setPrefWidth(330);}
    private void doAction(String action){ Pedido p=table.getSelectionModel().getSelectedItem(); if(p==null){alert("Selecciona un pedido","Primero selecciona una fila de la tabla.");return;} try{switch(action){case "Validar"->{var result=service.procesarPedido(p);alert("Validación",result.toString());}case "Pagar"->{service.pagarPedido(p); alert("Pago registrado", "El pedido " + p.getId() + " ahora está Pagado.");}
        case "Preparar"->{service.prepararPedido(p); alert("Pedido en preparación", "El pedido " + p.getId() + " ahora está EnPreparacion.");}
        case "Enviar"->{service.enviarPedido(p); alert("Pedido enviado", "El pedido " + p.getId() + " ahora está Enviado.");}
        case "Entregar"->{service.entregarPedido(p); alert("Pedido entregado", "El pedido " + p.getId() + " ahora está Entregado.");}
        case "Cancelar"->{service.cancelarPedido(p); alert("Pedido cancelado", "El pedido " + p.getId() + " ahora está Cancelado.");}case "Descuento"->{ TextInputDialog input=new TextInputDialog("10"); input.setTitle("Aplicar descuento"); input.setHeaderText("Descuento para el pedido "+p.getId()); input.setContentText("Porcentaje (0 a 100):"); Optional<String> value=input.showAndWait(); if(value.isEmpty()) return; BigDecimal pct=new BigDecimal(value.get().trim().replace(",",".")); service.aplicarDescuento(p,pct); alert("Descuento aplicado","Descuento: "+pct.stripTrailingZeros().toPlainString()+"%\nValor descontado: "+money(p.getMontoDescuento())+"\nNuevo total: "+money(p.getTotal())); }} refreshCurrentPage();}catch(Exception ex){alert("No se pudo realizar la acción",ex.getMessage()); refreshCurrentPage();}}
    /** Consulta una sola vez el repositorio y actualiza todos los datos visibles. */
    private void refresh(){
        List<Pedido> pedidosActuales = service.listarPedidos();
        visibleOrders.setAll(pedidosActuales);
        table.setItems(visibleOrders);
        table.refresh();

        Map<String, Long> countsByState = pedidosActuales.stream().collect(
                java.util.stream.Collectors.groupingBy(
                        pedido -> pedido.getEstado().getNombre(),
                        java.util.stream.Collectors.counting()));
        BigDecimal sum = pedidosActuales.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalOrders.setText(String.valueOf(pedidosActuales.size()));
        pendingOrders.setText(String.valueOf(countsByState.getOrDefault("Pendiente", 0L)));
        paidOrders.setText(String.valueOf(countsByState.getOrDefault("Pagado", 0L)));
        shippedOrders.setText(String.valueOf(countsByState.getOrDefault("Enviado", 0L)));
        deliveredOrders.setText(String.valueOf(countsByState.getOrDefault("Entregado", 0L)));
        revenue.setText(money(sum));
    }
    private Label metricValue(){Label l=new Label("0");l.getStyleClass().add("metric-value");return l;}
    private String money(BigDecimal n){return NumberFormat.getCurrencyInstance(new Locale("es","CO")).format(n);}
    private void alert(String title,String text){Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(title);a.setHeaderText(title);a.setContentText(text==null?"":text);a.showAndWait();}
    public static void main(String[] args){launch(args);}
}
