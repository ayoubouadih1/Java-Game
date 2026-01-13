package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.DatabaseManager;
import com.baccalaureat.service.FirebaseMultiplayerService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MultiplayerController {
    @FXML private RadioButton rbHost;
    @FXML private RadioButton rbJoin;
    @FXML private TextField txtPlayerName;
    @FXML private TextField txtGameCode;
    @FXML private Label lblGameCode;
    @FXML private Button btnStart;
    @FXML private Button btnBack;
    @FXML private Label lblStatus;

    private FirebaseMultiplayerService multiplayerService;
    private List<Category> categories;
    private String selectedLetter;
    private boolean gameCreated = false;

    @FXML
    public void initialize() {
        categories = DatabaseManager.getInstance().getAllCategories();
        multiplayerService = new FirebaseMultiplayerService();
        
        // Configurer les listeners Firebase
        multiplayerService.addListener(new FirebaseMultiplayerService.GameStateListener() {
            @Override
            public void onPlayerJoined(String playerName) {
                Platform.runLater(() -> {
                    lblStatus.setText("Joueur connecté: " + playerName);
                    if (multiplayerService.isHost()) {
                        btnStart.setDisable(false);
                        lblStatus.setText("Joueur connecté: " + playerName + "\nCliquez sur 'Commencer' pour démarrer.");
                    }
                });
            }

            @Override
            public void onGameStarted(String letter) {
                Platform.runLater(() -> {
                    selectedLetter = letter;
                    startGame(false, letter);
                });
            }

            @Override
            public void onPlayerFinished(String playerName, java.util.Map<Integer, String> answers, int score) {
                // Géré dans GameController
            }

            @Override
            public void onGameEnded(java.util.Map<String, Integer> finalScores) {
                // Géré dans GameController
            }

            @Override
            public void onError(String error) {
                Platform.runLater(() -> {
                    showError("Erreur", error);
                });
            }
        });
        
        ToggleGroup group = new ToggleGroup();
        rbHost.setToggleGroup(group);
        rbJoin.setToggleGroup(group);
        rbHost.setSelected(true);
        
        updateUI();
        
        rbHost.selectedProperty().addListener((obs, oldVal, newVal) -> updateUI());
        rbJoin.selectedProperty().addListener((obs, oldVal, newVal) -> updateUI());
    }

    private void updateUI() {
        boolean isHost = rbHost.isSelected();
        txtGameCode.setDisable(isHost);
        lblGameCode.setDisable(isHost);
        if (isHost) {
            lblGameCode.setText("Code de la partie:");
            txtGameCode.setPromptText("Sera généré automatiquement");
        } else {
            lblGameCode.setText("Code de la partie:");
            txtGameCode.setPromptText("Entrez le code (ex: ABC12)");
        }
    }

    @FXML
    private void onStartClick() {
        String playerName = txtPlayerName.getText().trim();
        if (playerName.isEmpty()) {
            showError("Erreur", "Veuillez entrer votre nom");
            return;
        }

        if (rbHost.isSelected()) {
            if (!gameCreated) {
                // Première fois : créer la partie
                btnStart.setDisable(true);
                String letter = MainController.getRandomLetter();
                selectedLetter = letter;
                
                // Créer la partie de manière asynchrone
                new Thread(() -> {
                    String result = multiplayerService.createGame(playerName, letter, categories);
                    Platform.runLater(() -> {
                        lblStatus.setText(result);
                        if (result.contains("créée") || result.contains("Code:")) {
                            // Extraire le code de la partie
                            String gameCode = multiplayerService.getCurrentGameId();
                            txtGameCode.setText(gameCode);
                            txtGameCode.setDisable(false);
                            lblStatus.setText(result + "\nEn attente d'un autre joueur...");
                            lblStatus.setStyle("-fx-text-fill: green;");
                            gameCreated = true;
                            btnStart.setText("Démarrer la partie");
                            // Le bouton sera réactivé quand un joueur rejoint (dans onPlayerJoined)
                        } else {
                            btnStart.setDisable(false);
                            showError("Erreur", result);
                        }
                    });
                }).start();
            } else {
                // Deuxième fois : démarrer la partie
                if (multiplayerService.isHost()) {
                    multiplayerService.startGame();
                    lblStatus.setText("Partie démarrée !");
                }
            }
        } else {
            String gameCode = txtGameCode.getText().trim().toUpperCase();
            if (gameCode.isEmpty()) {
                showError("Erreur", "Veuillez entrer le code de la partie");
                return;
            }
            
            btnStart.setDisable(true);
            lblStatus.setText("Connexion en cours...");
            
            // Rejoindre la partie de manière asynchrone
            new Thread(() -> {
                String result = multiplayerService.joinGame(gameCode, playerName);
                Platform.runLater(() -> {
                    if (result.contains("réussie") || result.contains("Connexion")) {
                        lblStatus.setText(result);
                        lblStatus.setStyle("-fx-text-fill: green;");
                    } else {
                        btnStart.setDisable(false);
                        showError("Erreur", result);
                    }
                });
            }).start();
        }
    }

    private void startGame(boolean isHost, String letter) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baccalaureat/view/game.fxml"));
            Parent root = loader.load();
            GameController controller = loader.getController();
            controller.setGameMode(true);
            controller.setCategories(categories);
            controller.setMultiplayerService(multiplayerService);
            if (letter != null) {
                controller.setLetter(letter);
            }
            
            Stage stage = (Stage) btnStart.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            showError("Erreur", "Impossible de charger l'écran de jeu: " + e.getMessage());
        }
    }

    @FXML
    private void onBackClick() {
        multiplayerService.cleanup();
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
