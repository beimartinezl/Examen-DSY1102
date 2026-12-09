package cl.duoc.bicilog;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        URL fxmlUrl = App.class.getResource("/cl/duoc/bicilog/view/main-view.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = App.class.getResource("/cl.duoc.bicilog.view/main-view.fxml");
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró main-view.fxml en resources.");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        Scene scene = new Scene(root);

        URL cssUrl = App.class.getResource("/css/estilos.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Aviso: no se encontró /css/estilos.css en resources.");
        }

        stage.setTitle("BICILOG - Sistema de gestión de envíos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}