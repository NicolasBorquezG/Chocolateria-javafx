package cl.elprofecarreno.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    public static final double HOME_WIDTH  = 1180;
    public static final double HOME_HEIGHT = 720;

    @Override public void start(Stage stage) throws Exception {
        Parent root = getLoadFXML("/views/home");
        Scene scene = new Scene(root, HOME_WIDTH, HOME_HEIGHT);
        scene.getStylesheets().add(
            App.class.getResource("/styles/styles.css").toExternalForm());
        stage.setTitle("Chocolatería Dulce Cacao");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static Parent getLoadFXML(String fxml) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) { launch(); }
}