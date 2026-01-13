package com.baccalaureat.controller;

import com.baccalaureat.util.ConfigManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class SettingsController {
    @FXML private TextField txtApiUrl;
    @FXML private TextField txtPort;
    @FXML private TextField txtTimer;
    @FXML private Button btnSave;
    @FXML private Button btnBack;

    private ConfigManager configManager;

    @FXML
    public void initialize() {
        configManager = ConfigManager.getInstance();
        loadSettings();
    }

    private void loadSettings() {
        txtApiUrl.setText(configManager.getApiUrl());
        txtPort.setText(String.valueOf(configManager.getMultiplayerPort()));
        txtTimer.setText(String.valueOf(configManager.getGameTimerSeconds()));
    }

    @FXML
    private void onSaveClick() {
        try {
            configManager.setApiUrl(txtApiUrl.getText().trim());
            configManager.setGameTimerSeconds(Integer.parseInt(txtTimer.getText().trim()));
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Paramètres sauvegardés avec succès");
            alert.showAndWait();
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez entrer des valeurs numériques valides");
            alert.showAndWait();
        }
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
}
