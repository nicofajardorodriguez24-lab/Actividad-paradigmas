package co.edu.poli.Actividad10; // Ajusta al paquete donde está App.java

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Carga directamente tu FXML del CRUD
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/co/edu/poli/actividad1/vista/formulario.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 640, 480);
        stage.setTitle("CRUD Visual");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
