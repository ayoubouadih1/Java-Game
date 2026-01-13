package com.baccalaureat;

import com.baccalaureat.controller.MainController;
import com.baccalaureat.model.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Initialiser la base de données
        DatabaseManager.getInstance().initializeDatabase();
        
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/baccalaureat/view/main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 700);
        scene.getStylesheets().add(getClass().getResource("/com/baccalaureat/view/styles.css").toExternalForm());
        stage.setTitle("Baccalauréat+ - لعبة الحروف");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
