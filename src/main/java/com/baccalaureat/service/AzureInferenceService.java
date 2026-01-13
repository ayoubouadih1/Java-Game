package com.baccalaureat.service;

import com.baccalaureat.util.ConfigManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Service pour valider les mots via l'API Azure Inference (Chat Completions)
 */
public class AzureInferenceService {
    private final OkHttpClient httpClient;
    private final ConfigManager configManager;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public AzureInferenceService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
        this.configManager = ConfigManager.getInstance();
    }

    /**
     * Valide un mot en utilisant l'API Azure Inference
     * @param word Le mot à valider
     * @return true si le mot est valide, false sinon
     */
    public boolean validateWord(String word) {
        if (!configManager.isAzureApiEnabled()) {
            return false;
        }

        String apiKey = configManager.getAzureApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.err.println("Clé API Azure non configurée");
            return false;
        }

        try {
            String apiUrl = configManager.getAzureApiUrl();
            String model = configManager.getAzureApiModel();

            // Construire le prompt pour valider le mot
            String prompt = String.format(
                "Réponds uniquement par 'OUI' si le mot '%s' est un mot valide en français, sinon réponds 'NON'.",
                word
            );

            // Construire le body JSON pour l'API Azure
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", model);
            
            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);
            requestBody.add("messages", messages);
            
            requestBody.addProperty("temperature", 0.3);
            requestBody.addProperty("max_tokens", 10);

            // Créer la requête POST
            RequestBody body = RequestBody.create(requestBody.toString(), JSON);
            Request request = new Request.Builder()
                    .url(apiUrl)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    return parseAzureResponse(responseBody);
                } else {
                    System.err.println("Erreur API Azure: " + response.code() + " - " + response.message());
                    if (response.body() != null) {
                        System.err.println("Réponse: " + response.body().string());
                    }
                    return false;
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'appel à l'API Azure: " + e.getMessage());
            return false;
        }
    }

    /**
     * Parse la réponse de l'API Azure pour déterminer si le mot est valide
     */
    private boolean parseAzureResponse(String responseBody) {
        try {
            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
            
            // L'API Azure retourne la structure suivante:
            // {
            //   "choices": [
            //     {
            //       "message": {
            //         "content": "OUI" ou "NON"
            //       }
            //     }
            //   ]
            // }
            
            if (jsonResponse.has("choices")) {
                JsonArray choices = jsonResponse.getAsJsonArray("choices");
                if (choices.size() > 0) {
                    JsonObject firstChoice = choices.get(0).getAsJsonObject();
                    if (firstChoice.has("message")) {
                        JsonObject message = firstChoice.getAsJsonObject("message");
                        if (message.has("content")) {
                            String content = message.get("content").getAsString().trim().toUpperCase();
                            return content.contains("OUI") || content.startsWith("O");
                        }
                    }
                }
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("Erreur lors du parsing de la réponse Azure: " + e.getMessage());
            return false;
        }
    }
}
