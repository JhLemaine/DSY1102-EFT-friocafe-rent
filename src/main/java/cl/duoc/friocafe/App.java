package cl.duoc.friocafe;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/friocafe/view/main.fxml"));
        Scene scene = new Scene(loader.load(), 980, 620);
        stage.setTitle("Frío&Café Rent - Gestión de Arriendo de Equipos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}