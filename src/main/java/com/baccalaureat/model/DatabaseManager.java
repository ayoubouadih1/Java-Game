package com.baccalaureat.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:baccalaureat.db";

    private DatabaseManager() {
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void initializeDatabase() {
        try (Connection conn = getConnection()) {
            // Table des catégories
            String createCategoriesTable = """
                CREATE TABLE IF NOT EXISTS categories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    order_index INTEGER NOT NULL DEFAULT 0
                )
            """;

            // Table des mots validés
            String createWordsTable = """
                CREATE TABLE IF NOT EXISTS validated_words (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    word TEXT NOT NULL,
                    letter TEXT NOT NULL,
                    category_id INTEGER,
                    validated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (category_id) REFERENCES categories(id),
                    UNIQUE(word, letter, category_id)
                )
            """;

            // Table des sessions de jeu
            String createSessionsTable = """
                CREATE TABLE IF NOT EXISTS game_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    session_id TEXT,
                    letter TEXT NOT NULL,
                    player_name TEXT NOT NULL,
                    start_time TIMESTAMP,
                    end_time TIMESTAMP,
                    is_multiplayer INTEGER DEFAULT 0
                )
            """;

            // Table des réponses
            String createAnswersTable = """
                CREATE TABLE IF NOT EXISTS answers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    session_id INTEGER,
                    category_id INTEGER,
                    word TEXT NOT NULL,
                    is_valid INTEGER DEFAULT 1,
                    FOREIGN KEY (session_id) REFERENCES game_sessions(id),
                    FOREIGN KEY (category_id) REFERENCES categories(id)
                )
            """;

            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createCategoriesTable);
                stmt.execute(createWordsTable);
                stmt.execute(createSessionsTable);
                stmt.execute(createAnswersTable);
            }

            // Insérer des catégories par défaut si la table est vide
            if (getAllCategories().isEmpty()) {
                insertDefaultCategories(conn);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'initialisation de la base de données: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void insertDefaultCategories(Connection conn) throws SQLException {
        String[] defaultCategories = {
            "Pays", "Ville", "Animal", "Plante", "Prénom",
            "Objet", "Couleur", "Métier", "Sport", "Aliment"
        };

        String sql = "INSERT INTO categories (name, order_index) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < defaultCategories.length; i++) {
                pstmt.setString(1, defaultCategories[i]);
                pstmt.setInt(2, i);
                pstmt.executeUpdate();
            }
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY order_index";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(new Category(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("order_index")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des catégories: " + e.getMessage());
        }
        return categories;
    }
}
