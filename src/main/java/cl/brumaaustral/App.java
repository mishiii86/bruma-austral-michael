package cl.brumaaustral;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/brumaaustral/view/MainView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 960, 620);
        scene.getStylesheets().add(getClass().getResource("/cl/brumaaustral/css/styles.css").toExternalForm());

        primaryStage.setTitle("Bruma Austral - Gestión de Pedidos de Café");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(560);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
