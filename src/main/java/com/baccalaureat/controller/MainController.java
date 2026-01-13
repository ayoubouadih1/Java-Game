package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.DatabaseManager;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.service.WordValidationService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Random;

public class MainController {
    @FXML private Button btnSolo;
    @FXML private Button btnMultiplayer;
    @FXML private Button btnManageCategories;
    @FXML private Button btnSettings;
    @FXML private Label lblTitle;

    private List<Category> categories;

    @FXML
    public void initialize() {
        categories = DatabaseManager.getInstance().getAllCategories();
    }

    @FXML
    private void onSoloClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/game.fxml"));
            Parent root = loader.load();
            GameController controller = loader.getController();
            controller.setGameMode(false);
            controller.setCategories(categories);
            
            Stage stage = (Stage) btnSolo.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            showError("Erreur", "Impossible de charger l'écran de jeu: " + e.getMessage());
        }
    }

    @FXML
    private void onMultiplayerClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/local-multiplayer-setup.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnMultiplayer.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            showError("Erreur", "Impossible de charger l'écran multijoueur: " + e.getMessage());
        }
    }

    @FXML
    private void onManageCategoriesClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/categories.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnManageCategories.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            showError("Erreur", "Impossible de charger l'écran de gestion des catégories: " + e.getMessage());
        }
    }

    @FXML
    private void onSettingsClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/settings.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnSettings.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            showError("Erreur", "Impossible de charger l'écran des paramètres: " + e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static String getRandomLetter() {
        String[] letters = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", 
                           "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
        return letters[new Random().nextInt(letters.length)];
    }
}
