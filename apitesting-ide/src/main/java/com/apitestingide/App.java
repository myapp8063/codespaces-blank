package com.apitestingide;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("MainView.fxml")));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource("/com/apitestingide/json-highlighting.css")).toExternalForm());
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource("/com/apitestingide/java-syntax.css")).toExternalForm());
        stage.setScene(scene);
        stage.setTitle("API Testing IDE");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}