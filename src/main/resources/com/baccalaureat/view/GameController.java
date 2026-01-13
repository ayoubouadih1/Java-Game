package com.baccalaureat.controller;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.service.WordValidationService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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

    public void initialize() {
        answerFields = new HashMap<>();
        validationService = new WordValidationService();
    }

    public void setGameMode(boolean multiplayer) {
        this.isMultiplayer = multiplayer;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        selectedLetter = MainController.getRandomLetter();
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
        if (timer != null) {
            timer.stop();
        }

        int validCount = 0;
        int totalCount = categories.size();
        StringBuilder results = new StringBuilder("Résultats:\n\n");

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
                    results.append("✓ ").append(category.getName())
                           .append(": ").append(word).append(" - ").append(result.getMessage()).append("\n");
                } else {
                    field.getStyleClass().removeAll("answer-valid");
                    field.getStyleClass().add("answer-invalid");
                    results.append("✗ ").append(category.getName())
                           .append(": ").append(word).append(" - ").append(result.getMessage()).append("\n");
                }
            } else {
                field.getStyleClass().removeAll("answer-valid");
                field.getStyleClass().add("answer-invalid");
                results.append("✗ ").append(category.getName()).append(": Vide\n");
            }
        }

        gameSession.setEndTime(LocalDateTime.now());

        results.append("\nScore: ").append(validCount).append("/").append(totalCount);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Résultats");
        alert.setHeaderText(null);
        alert.setContentText(results.toString());
        alert.setWidth(400);
        alert.showAndWait();

        // Retour au menu principal
        onBackClick();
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
