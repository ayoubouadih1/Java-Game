package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.service.FirebaseMultiplayerService;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameController {
    @FXML private Label lblLetter;
    @FXML private Label lblTimer;
    @FXML private VBox vboxCategories;
    @FXML private Button btnValidate;
    @FXML private Button btnBack;
    @FXML private ProgressBar progressBar;

    private List<Category> categories;
    private String selectedLetter;
    private boolean isMultiplayer;
    private Map<Integer, TextField> answerFields;
    private WordValidationService validationService;
    private GameSession gameSession;
    private Timeline timer;
    private int timeRemaining;
    private int totalTime;
    private FirebaseMultiplayerService multiplayerService;
    private boolean gameFinished = false;

    public void initialize() {
        answerFields = new HashMap<>();
        validationService = new WordValidationService();
    }

    public void setGameMode(boolean multiplayer) {
        this.isMultiplayer = multiplayer;
    }

    public void setMultiplayerService(FirebaseMultiplayerService service) {
        this.multiplayerService = service;
        if (service != null) {
            // Configurer les listeners pour le multijoueur
            service.addListener(new FirebaseMultiplayerService.GameStateListener() {
                @Override
                public void onPlayerJoined(String playerName) {
                    Platform.runLater(() -> {
                        // Notification optionnelle
                    });
                }

                @Override
                public void onGameStarted(String letter) {
                    Platform.runLater(() -> {
                        if (selectedLetter == null) {
                            selectedLetter = letter;
                            setupGame();
                        }
                    });
                }

                @Override
                public void onPlayerFinished(String playerName, Map<Integer, String> answers, int score) {
                    // L'autre joueur a terminé
                    Platform.runLater(() -> {
                        if (!gameFinished) {
                            // Afficher notification
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("Information");
                            alert.setHeaderText(null);
                            alert.setContentText(playerName + " a terminé! Score: " + score);
                            alert.showAndWait();
                        }
                    });
                }

                @Override
                public void onGameEnded(Map<String, Integer> finalScores) {
                    Platform.runLater(() -> {
                        showMultiplayerResults(finalScores);
                    });
                }

                @Override
                public void onError(String error) {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Erreur");
                        alert.setHeaderText(null);
                        alert.setContentText(error);
                        alert.showAndWait();
                    });
                }
            });
        }
    }

    public void setLetter(String letter) {
        this.selectedLetter = letter;
        if (categories != null) {
            setupGame();
        }
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        if (selectedLetter == null) {
            selectedLetter = MainController.getRandomLetter();
        }
        setupGame();
    }

    private void setupGame() {
        lblLetter.setText("Lettre: " + selectedLetter);
        lblLetter.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Créer les champs de saisie pour chaque catégorie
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

        // Initialiser la session de jeu
        gameSession = new GameSession(selectedLetter, "Joueur");
        gameSession.setMultiplayer(isMultiplayer);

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
        int minutes = timeRemaining / 60;
        int seconds = timeRemaining % 60;
        lblTimer.setText(String.format("Temps: %02d:%02d", minutes, seconds));
        
        double progress = (double) timeRemaining / totalTime;
        progressBar.setProgress(progress);

        if (timeRemaining <= 30) {
            lblTimer.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        } else {
            lblTimer.setStyle("-fx-text-fill: black;");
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
        Map<Integer, String> answers = new HashMap<>();

        for (Category category : categories) {
            TextField field = answerFields.get(category.getId());
            String word = field.getText().trim();
            answers.put(category.getId(), word);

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
        btnValidate.setDisable(true);

        // Si c'est multijoueur, envoyer les réponses à Firebase
        if (isMultiplayer && multiplayerService != null) {
            multiplayerService.submitAnswers(answers, validCount);
            
            // Afficher message d'attente
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("En attente");
            alert.setHeaderText(null);
            alert.setContentText("Vous avez terminé! En attente de l'autre joueur...\n\nVotre score: " + validCount + "/" + totalCount);
            alert.showAndWait();
        } else {
            // Mode solo - afficher les résultats immédiatement
            showSoloResults(validCount, totalCount);
        }
    }

    private void showSoloResults(int validCount, int totalCount) {
        StringBuilder results = new StringBuilder("Résultats:\n\n");
        for (Category category : categories) {
            TextField field = answerFields.get(category.getId());
            String word = field.getText().trim();
            if (!word.isEmpty()) {
                WordValidationService.ValidationResult result = 
                    validationService.validateWord(word, selectedLetter, category);
                results.append(result.isValid() ? "✓ " : "✗ ")
                       .append(category.getName()).append(": ").append(word);
                if (!result.isValid()) {
                    results.append(" - ").append(result.getMessage());
                }
                results.append("\n");
            } else {
                results.append("✗ ").append(category.getName()).append(": Vide\n");
            }
        }
        results.append("\nScore: ").append(validCount).append("/").append(totalCount);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Résultats");
        alert.setHeaderText(null);
        alert.setContentText(results.toString());
        alert.setWidth(400);
        alert.showAndWait();

        onBackClick();
    }

    private void showMultiplayerResults(Map<String, Integer> finalScores) {
        if (finalScores.size() < 2) {
            return;
        }

        StringBuilder results = new StringBuilder("Résultats finaux:\n\n");
        List<Map.Entry<String, Integer>> sortedScores = new ArrayList<>(finalScores.entrySet());
        sortedScores.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (Map.Entry<String, Integer> entry : sortedScores) {
            results.append(entry.getKey()).append(": ").append(entry.getValue()).append(" points\n");
        }

        if (sortedScores.get(0).getValue() > sortedScores.get(1).getValue()) {
            results.append("\n🏆 ").append(sortedScores.get(0).getKey()).append(" gagne !");
        } else {
            results.append("\n🏆 Égalité !");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Résultats");
        alert.setHeaderText(null);
        alert.setContentText(results.toString());
        alert.setWidth(400);
        alert.showAndWait();

        if (multiplayerService != null) {
            multiplayerService.cleanup();
        }
        onBackClick();
    }

    @FXML
    private void onBackClick() {
        if (timer != null) {
            timer.stop();
        }
        
        if (multiplayerService != null) {
            multiplayerService.cleanup();
        }
        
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
