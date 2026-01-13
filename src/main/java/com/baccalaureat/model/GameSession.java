package com.baccalaureat.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class GameSession {
    private int id;
    private String sessionId;
    private String letter;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String playerName;
    private Map<Integer, String> answers; // categoryId -> word
    private boolean isMultiplayer;
    private boolean isHost;

    public GameSession() {
        this.answers = new HashMap<>();
    }

    public GameSession(String letter, String playerName) {
        this.letter = letter;
        this.playerName = playerName;
        this.startTime = LocalDateTime.now();
        this.answers = new HashMap<>();
        this.isMultiplayer = false;
        this.isHost = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getLetter() {
        return letter;
    }

    public void setLetter(String letter) {
        this.letter = letter;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Map<Integer, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Integer, String> answers) {
        this.answers = answers;
    }

    public void addAnswer(int categoryId, String word) {
        this.answers.put(categoryId, word);
    }

    public boolean isMultiplayer() {
        return isMultiplayer;
    }

    public void setMultiplayer(boolean multiplayer) {
        isMultiplayer = multiplayer;
    }

    public boolean isHost() {
        return isHost;
    }

    public void setHost(boolean host) {
        isHost = host;
    }
}
