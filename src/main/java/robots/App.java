package robots;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {


    @Override
    public void start(Stage stage) {
        System.out.println("Starting Program\n\n\n\n");
        Scene scene = null;
        try { scene = new Scene(loadFXML("primary"), 1600, 960); }
        catch (NullPointerException e) { return; }
        scene.getStylesheets().add(getClass().getResource("/robots/app.css").toExternalForm());
        stage.setTitle("3181 Scouting");
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }

    private static Parent loadFXML(String fxml) {
        try {
            return new FXMLLoader(App.class.getResource(fxml + ".fxml")).load();
        } catch (Exception e) {
            System.out.println("Could not find FXML file. Check to see if " + fxml + ".fxml is in the folder or change the name: " + e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}