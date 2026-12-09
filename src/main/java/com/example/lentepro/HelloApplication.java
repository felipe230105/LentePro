package com.example.lentepro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1080, 640);
        scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());
        stage.setTitle("LentePro - Gestión de Arriendo de Equipos Fotográficos");
        stage.setScene(scene);
        stage.show();
    }
}