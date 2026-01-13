package com.baccalaureat.util;

import java.io.*;
import java.util.Properties;

public class ConfigManager {
    private static ConfigManager instance;
    private static final String CONFIG_FILE = "config.properties";
    private Properties properties;

    private ConfigManager() {
        loadProperties();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadProperties() {
        properties = new Properties();
        File configFile = new File(CONFIG_FILE);
        
        if (!configFile.exists()) {
            createDefaultConfig();
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la configuration: " + e.getMessage());
            createDefaultConfig();
        }
    }

    private void createDefaultConfig() {
        properties = new Properties();
        // API Free Dictionary (gratuite et publique)
        properties.setProperty("api.url", "https://api.dictionaryapi.dev/api/v2/entries/en/{word}");
        properties.setProperty("api.enabled", "true");
        properties.setProperty("multiplayer.port", "8888");
        properties.setProperty("game.timer.seconds", "300"); // 5 minutes par défaut
        // Firebase Realtime Database URL - À CONFIGURER
        properties.setProperty("firebase.url", "https://YOUR_PROJECT_ID-default-rtdb.firebaseio.com/games");
        // Azure Inference API (optionnel)
        properties.setProperty("azure.api.url", "https://models.inference.ai.azure.com/chat/completions");
        properties.setProperty("azure.api.key", "");
        properties.setProperty("azure.api.enabled", "false");
        properties.setProperty("azure.api.model", "gpt-4");
        
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "Configuration Baccalauréat+");
        } catch (IOException e) {
            System.err.println("Erreur lors de la création de la configuration: " + e.getMessage());
        }
    }

    public String getApiUrl() {
        return properties.getProperty("api.url", "");
    }

    public void setApiUrl(String url) {
        properties.setProperty("api.url", url);
        saveProperties();
    }

    public boolean isApiEnabled() {
        return Boolean.parseBoolean(properties.getProperty("api.enabled", "true"));
    }

    public int getMultiplayerPort() {
        return Integer.parseInt(properties.getProperty("multiplayer.port", "8888"));
    }

    public int getGameTimerSeconds() {
        return Integer.parseInt(properties.getProperty("game.timer.seconds", "300"));
    }

    public void setGameTimerSeconds(int seconds) {
        properties.setProperty("game.timer.seconds", String.valueOf(seconds));
        saveProperties();
    }

    public String getFirebaseUrl() {
        return properties.getProperty("firebase.url", "https://YOUR_PROJECT_ID-default-rtdb.firebaseio.com/games");
    }

    public void setFirebaseUrl(String url) {
        properties.setProperty("firebase.url", url);
        saveProperties();
    }

    public String getAzureApiUrl() {
        return properties.getProperty("azure.api.url", "https://models.inference.ai.azure.com/chat/completions");
    }

    public void setAzureApiUrl(String url) {
        properties.setProperty("azure.api.url", url);
        saveProperties();
    }

    public String getAzureApiKey() {
        return properties.getProperty("azure.api.key", "");
    }

    public void setAzureApiKey(String key) {
        properties.setProperty("azure.api.key", key);
        saveProperties();
    }

    public boolean isAzureApiEnabled() {
        return Boolean.parseBoolean(properties.getProperty("azure.api.enabled", "false"));
    }

    public void setAzureApiEnabled(boolean enabled) {
        properties.setProperty("azure.api.enabled", String.valueOf(enabled));
        saveProperties();
    }

    public String getAzureApiModel() {
        return properties.getProperty("azure.api.model", "gpt-4");
    }

    public void setAzureApiModel(String model) {
        properties.setProperty("azure.api.model", model);
        saveProperties();
    }

    private void saveProperties() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "Configuration Baccalauréat+");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la configuration: " + e.getMessage());
        }
    }
}
