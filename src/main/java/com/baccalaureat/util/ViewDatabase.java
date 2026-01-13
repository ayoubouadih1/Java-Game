package com.baccalaureat.util;

import com.baccalaureat.model.DatabaseManager;

import java.sql.*;

public class ViewDatabase {
    public static void main(String[] args) {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        try (Connection conn = dbManager.getConnection()) {
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║     BASE DE DONNEES: baccalaureat.db                      ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.println();
            
            // Afficher les tables
            System.out.println("📊 TABLES DISPONIBLES:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("  " + count + ". " + rs.getString("name"));
                }
                if (count == 0) {
                    System.out.println("  (Aucune table)");
                }
            }
            
            System.out.println("\n" + "═".repeat(65) + "\n");
            
            // Afficher les catégories
            System.out.println("📋 CATEGORIES:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM categories ORDER BY order_index")) {
                System.out.printf("%-5s %-25s %-10s%n", "ID", "Nom", "Ordre");
                System.out.println("-".repeat(45));
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.printf("%-5d %-25s %-10d%n", 
                        rs.getInt("id"), 
                        rs.getString("name"), 
                        rs.getInt("order_index"));
                }
                if (count == 0) {
                    System.out.println("  (Aucune catégorie)");
                }
            }
            
            System.out.println("\n" + "═".repeat(65) + "\n");
            
            // Afficher les mots validés
            System.out.println("💾 MOTS VALIDES (Cache):");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) as total FROM validated_words")) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    System.out.println("Total: " + total + " mots en cache");
                }
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT vw.word, vw.letter, c.name as category, vw.validated_at " +
                     "FROM validated_words vw " +
                     "JOIN categories c ON vw.category_id = c.id " +
                     "ORDER BY vw.validated_at DESC LIMIT 20")) {
                System.out.printf("%-15s %-5s %-20s %-20s%n", "Mot", "Lettre", "Categorie", "Date");
                System.out.println("-".repeat(65));
                int count = 0;
                while (rs.next()) {
                    count++;
                    String date = rs.getString("validated_at");
                    if (date != null && date.length() > 16) {
                        date = date.substring(0, 16);
                    }
                    System.out.printf("%-15s %-5s %-20s %-20s%n", 
                        rs.getString("word"), 
                        rs.getString("letter"), 
                        rs.getString("category"),
                        date != null ? date : "N/A");
                }
                if (count == 0) {
                    System.out.println("  (Aucun mot en cache)");
                }
            }
            
            System.out.println("\n" + "═".repeat(65) + "\n");
            
            // Afficher les sessions
            System.out.println("🎮 SESSIONS DE JEU (10 dernières):");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT * FROM game_sessions ORDER BY start_time DESC LIMIT 10")) {
                System.out.printf("%-5s %-15s %-5s %-8s %-20s %-20s%n", 
                    "ID", "Joueur", "Lettre", "Mode", "Debut", "Fin");
                System.out.println("-".repeat(80));
                int count = 0;
                while (rs.next()) {
                    count++;
                    String start = rs.getString("start_time");
                    String end = rs.getString("end_time");
                    if (start != null && start.length() > 16) start = start.substring(0, 16);
                    if (end != null && end.length() > 16) end = end.substring(0, 16);
                    
                    String mode = rs.getInt("is_multiplayer") == 1 ? "Multi" : "Solo";
                    
                    System.out.printf("%-5d %-15s %-5s %-8s %-20s %-20s%n", 
                        rs.getInt("id"), 
                        rs.getString("player_name"), 
                        rs.getString("letter"),
                        mode,
                        start != null ? start : "N/A",
                        end != null ? end : "N/A");
                }
                if (count == 0) {
                    System.out.println("  (Aucune session)");
                }
            }
            
            System.out.println("\n" + "═".repeat(65) + "\n");
            
            // Statistiques
            System.out.println("📊 STATISTIQUES:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT " +
                     "  (SELECT COUNT(*) FROM categories) as total_categories, " +
                     "  (SELECT COUNT(*) FROM validated_words) as total_words, " +
                     "  (SELECT COUNT(*) FROM game_sessions) as total_sessions")) {
                if (rs.next()) {
                    System.out.println("  Catégories: " + rs.getInt("total_categories"));
                    System.out.println("  Mots en cache: " + rs.getInt("total_words"));
                    System.out.println("  Sessions: " + rs.getInt("total_sessions"));
                }
            }
            
            System.out.println("\n" + "═".repeat(65));
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
