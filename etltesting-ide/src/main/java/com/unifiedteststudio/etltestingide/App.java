package com.unifiedteststudio.etltestingide;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/connection_view.fxml")
        );

        Scene scene = new Scene(loader.load(), 1200, 800);
        stage.setScene(scene);
        stage.setTitle("ETL Testing IDE");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}