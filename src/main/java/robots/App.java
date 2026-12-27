package robots;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    @FXML
    private static Scene scene;


    @Override
    public void start(Stage stage) throws IOException {
        System.out.println("Starting Program\n\n\n\n");
        Scene scene = new Scene(loadFXML("primary"), 1600, 960);
        scene.getStylesheets().add(getClass().getResource("/robots/app.css").toExternalForm());
        stage.setTitle("3181 Scouting");
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        return new FXMLLoader(App.class.getResource(fxml + ".fxml")).load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}