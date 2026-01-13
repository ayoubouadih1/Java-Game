package com.baccalaureat.service;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.util.ConfigManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Service multijoueur utilisant Firebase Realtime Database
 * Remplace l'ancienne implémentation basée sur les sockets
 */
public class FirebaseMultiplayerService {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final Gson gson;
    private final ConfigManager configManager;
    private String currentGameId;
    private String playerId;
    private boolean isHost;
    private Map<String, GameSession> playerSessions;
    private List<GameStateListener> listeners;
    
    // Interface pour écouter les changements d'état du jeu
    public interface GameStateListener {
        void onPlayerJoined(String playerName);
        void onGameStarted(String letter);
        void onPlayerFinished(String playerName, Map<Integer, String> answers, int score);
        void onGameEnded(Map<String, Integer> finalScores);
        void onError(String error);
    }
    
    public FirebaseMultiplayerService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
        this.configManager = ConfigManager.getInstance();
        this.playerSessions = new HashMap<>();
        this.listeners = new ArrayList<>();
    }
    
    private String getFirebaseUrl() {
        return configManager.getFirebaseUrl();
    }
    
    /**
     * Crée une nouvelle partie sur Firebase
     * @param playerName Nom du joueur hôte
     * @param letter Lettre sélectionnée
     * @param categories Liste des catégories
     * @return Le code de la partie (gameId) ou un message d'erreur
     */
    public String createGame(String playerName, String letter, List<Category> categories) {
        try {
            // Générer un ID unique pour la partie (4-6 caractères alphanumériques)
            currentGameId = generateGameCode();
            playerId = UUID.randomUUID().toString();
            isHost = true;
            
            // Préparer les données de la partie
            JsonObject gameData = new JsonObject();
            gameData.addProperty("gameId", currentGameId);
            gameData.addProperty("letter", letter);
            gameData.addProperty("status", "waiting"); // waiting, started, finished
            gameData.addProperty("createdAt", System.currentTimeMillis());
            gameData.addProperty("hostId", playerId);
            
            // Ajouter les catégories
            JsonObject categoriesJson = new JsonObject();
            for (Category cat : categories) {
                JsonObject catJson = new JsonObject();
                catJson.addProperty("id", cat.getId());
                catJson.addProperty("name", cat.getName());
                categoriesJson.add(String.valueOf(cat.getId()), catJson);
            }
            gameData.add("categories", categoriesJson);
            
            // Ajouter le joueur hôte
            JsonObject playersJson = new JsonObject();
            JsonObject hostJson = new JsonObject();
            hostJson.addProperty("name", playerName);
            hostJson.addProperty("isHost", true);
            hostJson.addProperty("joinedAt", System.currentTimeMillis());
            hostJson.addProperty("finished", false);
            playersJson.add(playerId, hostJson);
            gameData.add("players", playersJson);
            
            // Créer la partie dans Firebase
            String url = getFirebaseUrl() + "/" + currentGameId + ".json";
            RequestBody body = RequestBody.create(gson.toJson(gameData), JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .put(body)
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    // Démarrer l'écoute des changements
                    startListening();
                    return "Partie créée ! Code: " + currentGameId;
                } else {
                    return "Erreur lors de la création: " + response.message();
                }
            }
        } catch (Exception e) {
            return "Erreur: " + e.getMessage();
        }
    }
    
    /**
     * Rejoint une partie existante
     * @param gameCode Code de la partie à rejoindre
     * @param playerName Nom du joueur
     * @return Message de succès ou d'erreur
     */
    public String joinGame(String gameCode, String playerName) {
        try {
            currentGameId = gameCode.toUpperCase();
            playerId = UUID.randomUUID().toString();
            isHost = false;
            
            // Vérifier si la partie existe
            String url = getFirebaseUrl() + "/" + currentGameId + ".json";
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return "Partie introuvable. Vérifiez le code.";
                }
                
                String responseBody = response.body().string();
                if ("null".equals(responseBody.trim())) {
                    return "Partie introuvable. Vérifiez le code.";
                }
                
                JsonObject gameData = JsonParser.parseString(responseBody).getAsJsonObject();
                
                // Vérifier que la partie n'a pas déjà commencé
                String status = gameData.get("status").getAsString();
                if ("finished".equals(status)) {
                    return "Cette partie est terminée.";
                }
                
                // Ajouter le joueur à la partie
                JsonObject players = gameData.getAsJsonObject("players");
                if (players == null) {
                    players = new JsonObject();
                }
                
                // Vérifier qu'il n'y a pas déjà 2 joueurs
                if (players.size() >= 2) {
                    return "La partie est complète (2 joueurs maximum).";
                }
                
                JsonObject playerJson = new JsonObject();
                playerJson.addProperty("name", playerName);
                playerJson.addProperty("isHost", false);
                playerJson.addProperty("joinedAt", System.currentTimeMillis());
                playerJson.addProperty("finished", false);
                players.add(playerId, playerJson);
                
                // Mettre à jour la partie
                gameData.add("players", players);
                RequestBody body = RequestBody.create(gson.toJson(gameData), JSON);
                Request updateRequest = new Request.Builder()
                        .url(url)
                        .put(body)
                        .build();
                
                try (Response updateResponse = client.newCall(updateRequest).execute()) {
                    if (updateResponse.isSuccessful()) {
                        startListening();
                        return "Connexion réussie à la partie " + currentGameId;
                    } else {
                        return "Erreur lors de la connexion: " + updateResponse.message();
                    }
                }
            }
        } catch (Exception e) {
            return "Erreur: " + e.getMessage();
        }
    }
    
    /**
     * Démarre la partie (seulement pour l'hôte)
     */
    public void startGame() {
        if (!isHost || currentGameId == null) {
            return;
        }
        
        try {
            String url = getFirebaseUrl() + "/" + currentGameId + "/status.json";
            RequestBody body = RequestBody.create("\"started\"", JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .put(body)
                    .build();
            
            client.newCall(request).execute().close();
        } catch (Exception e) {
            notifyListeners(error -> error.onError("Erreur lors du démarrage: " + e.getMessage()));
        }
    }
    
    /**
     * Envoie les réponses du joueur
     */
    public void submitAnswers(Map<Integer, String> answers, int score) {
        if (currentGameId == null || playerId == null) {
            return;
        }
        
        try {
            String url = getFirebaseUrl() + "/" + currentGameId + "/players/" + playerId + ".json";
            
            // Récupérer les données actuelles du joueur
            Request getRequest = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            try (Response response = client.newCall(getRequest).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject playerData = JsonParser.parseString(response.body().string()).getAsJsonObject();
                    playerData.addProperty("finished", true);
                    playerData.addProperty("score", score);
                    
                    // Ajouter les réponses
                    JsonObject answersJson = new JsonObject();
                    for (Map.Entry<Integer, String> entry : answers.entrySet()) {
                        answersJson.addProperty(String.valueOf(entry.getKey()), entry.getValue());
                    }
                    playerData.add("answers", answersJson);
                    playerData.addProperty("finishedAt", System.currentTimeMillis());
                    
                    // Mettre à jour
                    RequestBody body = RequestBody.create(gson.toJson(playerData), JSON);
                    Request updateRequest = new Request.Builder()
                            .url(url)
                            .put(body)
                            .build();
                    
                    client.newCall(updateRequest).execute().close();
                }
            }
        } catch (Exception e) {
            notifyListeners(listener -> listener.onError("Erreur lors de l'envoi: " + e.getMessage()));
        }
    }
    
    /**
     * Écoute les changements dans Firebase en utilisant le SSE (Server-Sent Events)
     * ou polling
     */
    private void startListening() {
        if (currentGameId == null) {
            return;
        }
        
        // Utiliser un thread pour écouter les changements
        new Thread(() -> {
            while (currentGameId != null) {
                try {
                    String url = getFirebaseUrl() + "/" + currentGameId + ".json";
                    Request request = new Request.Builder()
                            .url(url)
                            .get()
                            .build();
                    
                    try (Response response = client.newCall(request).execute()) {
                        if (response.isSuccessful() && response.body() != null) {
                            String responseBody = response.body().string();
                            if (!"null".equals(responseBody.trim())) {
                                processGameUpdate(responseBody);
                            }
                        }
                    }
                    
                    Thread.sleep(1000); // Polling toutes les secondes
                } catch (Exception e) {
                    if (currentGameId != null) {
                        notifyListeners(listener -> listener.onError("Erreur d'écoute: " + e.getMessage()));
                    }
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ie) {
                        break;
                    }
                }
            }
        }).start();
    }
    
    /**
     * Traite les mises à jour de la partie
     */
    private void processGameUpdate(String jsonData) {
        try {
            JsonObject gameData = JsonParser.parseString(jsonData).getAsJsonObject();
            
            // Vérifier les nouveaux joueurs
            JsonObject players = gameData.getAsJsonObject("players");
            if (players != null) {
                for (String pid : players.keySet()) {
                    if (!pid.equals(playerId) && !playerSessions.containsKey(pid)) {
                        JsonObject player = players.getAsJsonObject(pid);
                        String playerName = player.get("name").getAsString();
                        playerSessions.put(pid, new GameSession("", playerName));
                        notifyListeners(listener -> listener.onPlayerJoined(playerName));
                    }
                }
            }
            
            // Vérifier le statut de la partie
            String status = gameData.get("status").getAsString();
            if ("started".equals(status) && players != null && players.size() == 2) {
                String letter = gameData.get("letter").getAsString();
                notifyListeners(listener -> listener.onGameStarted(letter));
            }
            
            // Vérifier si les joueurs ont terminé
            if (players != null) {
                int finishedCount = 0;
                Map<String, Integer> scores = new HashMap<>();
                
                for (String pid : players.keySet()) {
                    JsonObject player = players.getAsJsonObject(pid);
                    boolean finished = player.has("finished") && player.get("finished").getAsBoolean();
                    
                    if (finished) {
                        finishedCount++;
                        String pname = player.get("name").getAsString();
                        int score = player.has("score") ? player.get("score").getAsInt() : 0;
                        scores.put(pname, score);
                        
                        if (!pid.equals(playerId) && player.has("answers")) {
                            JsonObject answers = player.getAsJsonObject("answers");
                            Map<Integer, String> answersMap = new HashMap<>();
                            for (String key : answers.keySet()) {
                                answersMap.put(Integer.parseInt(key), answers.get(key).getAsString());
                            }
                            notifyListeners(listener -> listener.onPlayerFinished(pname, answersMap, score));
                        }
                    }
                }
                
                if (finishedCount == 2 && "started".equals(status)) {
                    // Marquer la partie comme terminée
                    try {
                        String url = getFirebaseUrl() + "/" + currentGameId + "/status.json";
                        RequestBody body = RequestBody.create("\"finished\"", JSON);
                        Request request = new Request.Builder()
                                .url(url)
                                .put(body)
                                .build();
                        client.newCall(request).execute().close();
                    } catch (Exception e) {
                        // Ignorer
                    }
                    
                    notifyListeners(listener -> listener.onGameEnded(scores));
                }
            }
        } catch (Exception e) {
            notifyListeners(listener -> listener.onError("Erreur de traitement: " + e.getMessage()));
        }
    }
    
    /**
     * Ajoute un listener pour les événements du jeu
     */
    public void addListener(GameStateListener listener) {
        this.listeners.add(listener);
    }
    
    /**
     * Retire un listener
     */
    public void removeListener(GameStateListener listener) {
        this.listeners.remove(listener);
    }
    
    /**
     * Nettoie la partie de Firebase
     */
    public void cleanup() {
        if (currentGameId != null && isHost) {
            try {
                String url = getFirebaseUrl() + "/" + currentGameId + ".json";
                Request request = new Request.Builder()
                        .url(url)
                        .delete()
                        .build();
                client.newCall(request).execute().close();
            } catch (Exception e) {
                // Ignorer les erreurs de nettoyage
            }
        }
        currentGameId = null;
        playerId = null;
        playerSessions.clear();
        listeners.clear();
    }
    
    /**
     * Génère un code de partie aléatoire (4-6 caractères)
     */
    private String generateGameCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // Évite les caractères ambigus
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
    
    private void notifyListeners(java.util.function.Consumer<GameStateListener> action) {
        for (GameStateListener listener : new ArrayList<>(listeners)) {
            try {
                action.accept(listener);
            } catch (Exception e) {
                System.err.println("Erreur dans le listener: " + e.getMessage());
            }
        }
    }
    
    public String getCurrentGameId() {
        return currentGameId;
    }
    
    public boolean isHost() {
        return isHost;
    }
}
