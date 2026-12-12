package com.ajedrez;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

public class Main extends Application {
    @Override
    public void start(Stage escenario) throws Exception {
        URL fxmlUrl = getClass().getResource("/com/ajedrez/vista/main.fxml");
        Parent raiz = FXMLLoader.load(Objects.requireNonNull(fxmlUrl, "No se encontro main.fxml"));

        Scene escena = new Scene(raiz, 960, 700);

        escenario.setTitle("Ajedrez - JavaFX (FXML)");
        escenario.setScene(escena);
        escenario.setMinWidth(920);
        escenario.setMinHeight(660);
        escenario.centerOnScreen();
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
