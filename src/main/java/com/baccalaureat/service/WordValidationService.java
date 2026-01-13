package com.baccalaureat.service;

import com.baccalaureat.dao.WordDAO;
import com.baccalaureat.model.Category;
import com.baccalaureat.util.ConfigManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class WordValidationService {
    private final WordDAO wordDAO;
    private final OkHttpClient httpClient;
    private final ConfigManager configManager;
    private final AzureInferenceService azureService;

    public WordValidationService() {
        this.wordDAO = new WordDAO();
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build();
        this.configManager = ConfigManager.getInstance();
        this.azureService = new AzureInferenceService();
    }

    public ValidationResult validateWord(String word, String letter, Category category) {
        if (word == null || word.trim().isEmpty()) {
            return new ValidationResult(false, "Le mot ne peut pas être vide");
        }

        // Vérifier que le mot commence par la bonne lettre
        if (!word.toLowerCase().startsWith(letter.toLowerCase())) {
            return new ValidationResult(false, "Le mot doit commencer par la lettre '" + letter + "'");
        }

        // 1. Vérification dans la base locale
        if (wordDAO.isWordValidated(word, letter, category.getId())) {
            return new ValidationResult(true, "Mot validé (cache local)");
        }

        // 2. Validation via API web
        // Essayer d'abord Azure Inference API si activée
        if (configManager.isAzureApiEnabled()) {
            boolean isValid = azureService.validateWord(word);
            if (isValid) {
                wordDAO.insertValidatedWord(word, letter, category.getId());
                return new ValidationResult(true, "Mot validé via Azure API");
            }
        }
        
        // Sinon, essayer l'API de dictionnaire classique
        String apiUrl = configManager.getApiUrl();
        if (apiUrl != null && !apiUrl.isEmpty() && configManager.isApiEnabled()) {
            boolean isValid = validateViaAPI(word, apiUrl);
            if (isValid) {
                // 3. Insertion dans la base de données
                wordDAO.insertValidatedWord(word, letter, category.getId());
                return new ValidationResult(true, "Mot validé via API");
            } else {
                // Si l'API échoue mais que le mot semble valide (longueur > 2, pas de caractères spéciaux),
                // on peut l'accepter avec un avertissement (mode permissif)
                if (word.length() >= 2 && word.matches("^[a-zA-ZÀ-ÿ]+$")) {
                    // Accepter le mot même si l'API ne le trouve pas (pour les noms propres, mots français, etc.)
                    wordDAO.insertValidatedWord(word, letter, category.getId());
                    return new ValidationResult(true, "Mot accepté (non trouvé dans l'API mais format valide)");
                }
                return new ValidationResult(false, "Le mot n'a pas été trouvé dans le dictionnaire");
            }
        }

        // Si pas d'API configurée, accepter le mot (mode développement)
        wordDAO.insertValidatedWord(word, letter, category.getId());
        return new ValidationResult(true, "Mot accepté (pas de validation API)");
    }

    private boolean validateViaAPI(String word, String apiUrl) {
        // Essayer d'abord avec le mot tel quel (pour les noms propres)
        boolean result = tryValidateAPI(word, apiUrl);
        if (result) {
            return true;
        }
        
        // Si échec, essayer avec la première lettre en majuscule (pour les noms propres)
        if (word.length() > 0 && Character.isLowerCase(word.charAt(0))) {
            String capitalized = word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
            result = tryValidateAPI(capitalized, apiUrl);
            if (result) {
                return true;
            }
        }
        
        // Si échec, essayer en minuscules
        if (!word.equals(word.toLowerCase())) {
            result = tryValidateAPI(word.toLowerCase(), apiUrl);
            if (result) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean tryValidateAPI(String word, String apiUrl) {
        try {
            String url = apiUrl.replace("{word}", word);
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    if (responseBody.trim().isEmpty()) {
                        return false;
                    }
                    
                    try {
                        JsonElement jsonElement = JsonParser.parseString(responseBody);
                        
                        // L'API Free Dictionary retourne un tableau JSON
                        if (jsonElement.isJsonArray()) {
                            JsonArray jsonArray = jsonElement.getAsJsonArray();
                            // Si le tableau n'est pas vide, le mot existe
                            return jsonArray.size() > 0;
                        } 
                        // Si c'est un objet JSON
                        else if (jsonElement.isJsonObject()) {
                            JsonObject jsonObject = jsonElement.getAsJsonObject();
                            // Si l'objet a un champ "title", c'est généralement une erreur 404
                            if (jsonObject.has("title")) {
                                return false;
                            }
                            // Sinon, c'est probablement une réponse valide
                            return true;
                        }
                    } catch (Exception e) {
                        // Si on ne peut pas parser, considérer comme invalide
                        System.err.println("Erreur de parsing JSON: " + e.getMessage());
                        return false;
                    }
                } else {
                    // Code HTTP non 200, le mot n'existe probablement pas
                    return false;
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la validation API: " + e.getMessage());
        }
        return false;
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}
