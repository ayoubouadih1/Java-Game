package com.baccalaureat.service;

import com.baccalaureat.model.Category;
import com.baccalaureat.model.GameSession;
import com.baccalaureat.util.ConfigManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MultiplayerService {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private GameSession currentSession;
    private String selectedLetter;
    private List<Category> categories;
    private boolean gameStarted;
    private final ConfigManager configManager;

    public MultiplayerService() {
        this.clients = new ArrayList<>();
        this.configManager = ConfigManager.getInstance();
        this.gameStarted = false;
    }

    public String createGame(String playerName, String letter, List<Category> categories) {
        try {
            this.selectedLetter = letter;
            this.categories = categories;
            this.currentSession = new GameSession(letter, playerName);
            this.currentSession.setSessionId(UUID.randomUUID().toString());
            this.currentSession.setMultiplayer(true);
            this.currentSession.setHost(true);

            int port = configManager.getMultiplayerPort();
            serverSocket = new ServerSocket(port);
            
            // Accepter les connexions dans un thread séparé
            new Thread(this::acceptConnections).start();
            
            return "Partie créée sur le port " + port;
        } catch (IOException e) {
            return "Erreur lors de la création de la partie: " + e.getMessage();
        }
    }

    public String joinGame(String hostAddress, int port, String playerName) {
        try {
            Socket socket = new Socket(hostAddress, port);
            ClientHandler handler = new ClientHandler(socket, playerName, false);
            handler.start();
            return "Connexion réussie";
        } catch (IOException e) {
            return "Erreur lors de la connexion: " + e.getMessage();
        }
    }

    private void acceptConnections() {
        while (serverSocket != null && !serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, "Joueur", true);
                clients.add(handler);
                handler.start();
            } catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    System.err.println("Erreur lors de l'acceptation de connexion: " + e.getMessage());
                }
            }
        }
    }

    public void startGame() {
        gameStarted = true;
        broadcastMessage("GAME_START:" + selectedLetter);
    }

    public void broadcastMessage(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public void stopServer() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            for (ClientHandler client : clients) {
                client.close();
            }
            clients.clear();
        } catch (IOException e) {
            System.err.println("Erreur lors de l'arrêt du serveur: " + e.getMessage());
        }
    }

    private class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String playerName;
        private boolean isHost;

        public ClientHandler(Socket socket, String playerName, boolean isHost) {
            this.socket = socket;
            this.playerName = playerName;
            this.isHost = isHost;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Envoyer les informations de la partie
                out.println("LETTER:" + selectedLetter);
                out.println("CATEGORIES:" + categories.size());

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    // Traiter les messages du client
                    System.out.println("Message reçu: " + inputLine);
                }
            } catch (IOException e) {
                System.err.println("Erreur dans ClientHandler: " + e.getMessage());
            } finally {
                close();
            }
        }

        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        public void close() {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Erreur lors de la fermeture du client: " + e.getMessage());
            }
        }
    }
}
