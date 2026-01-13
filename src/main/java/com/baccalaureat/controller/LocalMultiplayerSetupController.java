package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.DatabaseManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class LocalMultiplayerSetupController {
    @FXML private TextField txtPlayer1Name;
    @FXML private TextField txtPlayer2Name;
    @FXML private Button btnStart;
    @FXML private Button btnBack;

    private List<Category> categories;

    @FXML
    public void initialize() {
        categories = DatabaseManager.getInstance().getAllCategories();
    }

    @FXML
    private void onStartClick() {
        String player1Name = txtPlayer1Name.getText().trim();
        String player2Name = txtPlayer2Name.getText().trim();

        if (player1Name.isEmpty()) {
            player1Name = "Joueur 1";
        }
        if (player2Name.isEmpty()) {
            player2Name = "Joueur 2";
        }

        // Générer une lettre aléatoire commune
        String letter = MainController.getRandomLetter();

        try {
            // Ouvrir la fenêtre pour le joueur 1
            openPlayerWindow(player1Name, letter, 1);
            
            // Ouvrir la fenêtre pour le joueur 2
            openPlayerWindow(player2Name, letter, 2);

            // Fermer la fenêtre de configuration
            Stage stage = (Stage) btnStart.getScene().getWindow();
            stage.close();
        } catch (IOException e) {
            showError("Erreur", "Impossible d'ouvrir les fenêtres de jeu: " + e.getMessage());
        }
    }

    private void openPlayerWindow(String playerName, String letter, int playerNumber) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/local-game.fxml"));
        Parent root = loader.load();
        LocalGameController controller = loader.getController();
        controller.setPlayerName(playerName);
        controller.setLetter(letter);
        controller.setCategories(categories);
        controller.setPlayerNumber(playerNumber);

        Stage stage = new Stage();
        stage.setTitle("Baccalauréat+ - " + playerName);
        stage.setScene(new Scene(root, 700, 800));
        stage.setX(playerNumber == 1 ? 100 : 850); // Positionner les fenêtres côte à côte
        stage.setY(100);
        stage.setOnCloseRequest(e -> controller.onWindowClose());
        stage.show();
    }

    @FXML
    private void onBackClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/main.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnBack.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
