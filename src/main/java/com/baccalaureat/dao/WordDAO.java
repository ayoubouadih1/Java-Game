package com.baccalaureat.dao;

import com.baccalaureat.model.DatabaseManager;

import java.sql.*;

public class WordDAO {
    private final DatabaseManager dbManager;

    public WordDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public boolean isWordValidated(String word, String letter, int categoryId) {
        String sql = "SELECT COUNT(*) FROM validated_words WHERE LOWER(word) = LOWER(?) AND LOWER(letter) = LOWER(?) AND category_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, word);
            pstmt.setString(2, letter);
            pstmt.setInt(3, categoryId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification du mot: " + e.getMessage());
        }
        return false;
    }

    public boolean insertValidatedWord(String word, String letter, int categoryId) {
        String sql = "INSERT OR IGNORE INTO validated_words (word, letter, category_id) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, word.toLowerCase());
            pstmt.setString(2, letter.toLowerCase());
            pstmt.setInt(3, categoryId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion du mot validé: " + e.getMessage());
            return false;
        }
    }
}
