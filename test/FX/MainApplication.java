package Main;

import WebVisuClass.Version;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Scene scene = new Scene(FXMLLoader.load(getClass().getResource("MainView.fxml")));
        stage.setTitle("WebVisu Starter " + Version.version());
        var icon = getClass().getResourceAsStream("/Resources/icons8-applet-96.png");
        if (icon != null) stage.getIcons().add(new Image(icon));
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
