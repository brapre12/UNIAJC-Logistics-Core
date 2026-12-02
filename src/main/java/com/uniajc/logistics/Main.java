package com.uniajc.logistics;
import com.uniajc.logistics.repository.SQLitePedidoRepository;
import com.uniajc.logistics.servicio.LogisticsService;
import com.uniajc.logistics.ui.LogisticsView;
import javafx.application.Application;
import javafx.stage.Stage;
public class Main extends Application {
    @Override public void start(Stage stage) {
        LogisticsService service=new LogisticsService(new SQLitePedidoRepository("database/logistics.db"));
        new LogisticsView(service).mostrar(stage);
    }
    public static void main(String[] args){launch(args);}
}
