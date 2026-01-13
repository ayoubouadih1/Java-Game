package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.service.WordValidationService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalGameController {
    @FXML private Label lblPlayerName;
    @FXML private Label lblLetter;
    @FXML private Label lblTimer;
    @FXML private VBox vboxCategories;
    @FXML private Button btnValidate;
    @FXML private ProgressBar progressBar;

    private List<Category> categories;
    private String selectedLetter;
    private String playerName;
    private int playerNumber;
    private Map<Integer, TextField> answerFields;
    private WordValidationService validationService;
    private GameSession gameSession;
    private Timeline timer;
    private int timeRemaining;
    private int totalTime;
    private boolean gameFinished = false;

    // Références statiques pour la communication entre les deux fenêtres
    private static LocalGameController player1Controller;
    private static LocalGameController player2Controller;
    private static int finishedPlayers = 0;

    public void initialize() {
        answerFields = new HashMap<>();
        validationService = new WordValidationService();
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
        if (lblPlayerName != null) {
            lblPlayerName.setText(playerName);
        }
    }

    public void setLetter(String letter) {
        this.selectedLetter = letter;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        setupGame();
    }

    public void setPlayerNumber(int playerNumber) {
        this.playerNumber = playerNumber;
        if (playerNumber == 1) {
            player1Controller = this;
        } else {
            player2Controller = this;
        }
    }

    private void setupGame() {
        if (lblPlayerName != null) {
            lblPlayerName.setText(playerName);
            lblPlayerName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        }

        if (lblLetter != null) {
            lblLetter.setText("Lettre: " + selectedLetter);
            lblLetter.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        }

        // Créer les champs de saisie pour chaque catégorie
        if (vboxCategories != null) {
            vboxCategories.getChildren().clear();
            answerFields.clear();

            for (Category category : categories) {
                Label categoryLabel = new Label(category.getName() + ":");
                categoryLabel.getStyleClass().add("category-label");
                
                TextField answerField = new TextField();
                answerField.setPromptText("Entrez un mot commençant par " + selectedLetter);
                answerField.setPrefWidth(400);
                answerFields.put(category.getId(), answerField);

                VBox categoryBox = new VBox(5);
                categoryBox.getChildren().addAll(categoryLabel, answerField);
                vboxCategories.getChildren().add(categoryBox);
            }
        }

        // Initialiser la session de jeu
        gameSession = new GameSession(selectedLetter, playerName);

        // Démarrer le timer
        totalTime = 300; // 5 minutes par défaut
        timeRemaining = totalTime;
        startTimer();
    }

    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeRemaining--;
            updateTimerDisplay();
            if (timeRemaining <= 0) {
                timer.stop();
                validateAllAnswers();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        updateTimerDisplay();
    }

    private void updateTimerDisplay() {
        if (lblTimer != null) {
            int minutes = timeRemaining / 60;
            int seconds = timeRemaining % 60;
            lblTimer.setText(String.format("Temps: %02d:%02d", minutes, seconds));
            
            double progress = (double) timeRemaining / totalTime;
            if (progressBar != null) {
                progressBar.setProgress(progress);
            }

            if (timeRemaining <= 30) {
                lblTimer.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                lblTimer.setStyle("-fx-text-fill: black;");
            }
        }
    }

    @FXML
    private void onValidateClick() {
        validateAllAnswers();
    }

    private void validateAllAnswers() {
        if (gameFinished) {
            return;
        }

        if (timer != null) {
            timer.stop();
        }

        int validCount = 0;
        int totalCount = categories.size();

        for (Category category : categories) {
            TextField field = answerFields.get(category.getId());
            String word = field.getText().trim();

            if (!word.isEmpty()) {
                WordValidationService.ValidationResult result = 
                    validationService.validateWord(word, selectedLetter, category);
                
                if (result.isValid()) {
                    validCount++;
                    gameSession.addAnswer(category.getId(), word);
                    field.getStyleClass().removeAll("answer-invalid");
                    field.getStyleClass().add("answer-valid");
                } else {
                    field.getStyleClass().removeAll("answer-valid");
                    field.getStyleClass().add("answer-invalid");
                }
            } else {
                field.getStyleClass().removeAll("answer-valid");
                field.getStyleClass().add("answer-invalid");
            }
        }

        gameSession.setEndTime(LocalDateTime.now());
        gameFinished = true;

        // Désactiver les champs
        for (TextField field : answerFields.values()) {
            field.setDisable(true);
        }
        if (btnValidate != null) {
            btnValidate.setDisable(true);
        }

        // Notifier que ce joueur a terminé
        finishedPlayers++;
        
        // Si les deux joueurs ont terminé, afficher les résultats
        if (finishedPlayers >= 2) {
            Platform.runLater(() -> {
                showFinalResults();
            });
        } else {
            // Afficher un message d'attente
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("En attente");
            alert.setHeaderText(null);
            alert.setContentText("Vous avez terminé! En attente de l'autre joueur...\n\nVotre score: " + validCount + "/" + totalCount);
            alert.showAndWait();
        }
    }

    private void showFinalResults() {
        if (player1Controller == null || player2Controller == null) {
            return;
        }

        int score1 = calculateScore(player1Controller);
        int score2 = calculateScore(player2Controller);
        int totalCount = categories.size();

        String winner;
        if (score1 > score2) {
            winner = player1Controller.playerName + " gagne !";
        } else if (score2 > score1) {
            winner = player2Controller.playerName + " gagne !";
        } else {
            winner = "Égalité !";
        }

        StringBuilder results = new StringBuilder("Résultats finaux:\n\n");
        results.append(player1Controller.playerName).append(": ").append(score1).append("/").append(totalCount).append("\n");
        results.append(player2Controller.playerName).append(": ").append(score2).append("/").append(totalCount).append("\n\n");
        results.append("🏆 ").append(winner);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Résultats");
        alert.setHeaderText(null);
        alert.setContentText(results.toString());
        alert.setWidth(400);
        alert.showAndWait();

        // Fermer les deux fenêtres et retourner au menu
        Platform.runLater(() -> {
            if (player1Controller != null) {
                Stage stage1 = (Stage) player1Controller.btnValidate.getScene().getWindow();
                stage1.close();
            }
            if (player2Controller != null) {
                Stage stage2 = (Stage) player2Controller.btnValidate.getScene().getWindow();
                stage2.close();
            }
            
            // Réinitialiser pour la prochaine partie
            player1Controller = null;
            player2Controller = null;
            finishedPlayers = 0;
        });
    }

    private int calculateScore(LocalGameController controller) {
        int score = 0;
        for (Category category : categories) {
            TextField field = controller.answerFields.get(category.getId());
            if (field != null && !field.getText().trim().isEmpty()) {
                String word = field.getText().trim();
                WordValidationService.ValidationResult result = 
                    validationService.validateWord(word, selectedLetter, category);
                if (result.isValid()) {
                    score++;
                }
            }
        }
        return score;
    }

    public void onWindowClose() {
        if (timer != null) {
            timer.stop();
        }
        // Réinitialiser les références si cette fenêtre se ferme
        if (playerNumber == 1) {
            player1Controller = null;
        } else {
            player2Controller = null;
        }
        finishedPlayers = 0;
    }
}
