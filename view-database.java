import java.sql.*;
import java.util.Scanner;

public class view-database {
    public static void main(String[] args) {
        String dbPath = "baccalaureat.db";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            System.out.println("=== Base de donnees: " + dbPath + " ===\n");
            
            // Afficher les tables
            System.out.println("📊 TABLES DISPONIBLES:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")) {
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("name"));
                }
            }
            
            System.out.println("\n" + "=".repeat(60) + "\n");
            
            // Afficher les catégories
            System.out.println("📋 CATEGORIES:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM categories ORDER BY order_index")) {
                System.out.printf("%-5s %-20s %-10s%n", "ID", "Nom", "Ordre");
                System.out.println("-".repeat(40));
                while (rs.next()) {
                    System.out.printf("%-5d %-20s %-10d%n", 
                        rs.getInt("id"), 
                        rs.getString("name"), 
                        rs.getInt("order_index"));
                }
            }
            
            System.out.println("\n" + "=".repeat(60) + "\n");
            
            // Afficher les mots validés
            System.out.println("💾 MOTS VALIDES (Cache):");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) as total FROM validated_words")) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    System.out.println("Total: " + total + " mots");
                }
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT vw.word, vw.letter, c.name as category " +
                     "FROM validated_words vw " +
                     "JOIN categories c ON vw.category_id = c.id " +
                     "ORDER BY vw.validated_at DESC LIMIT 20")) {
                System.out.printf("%-15s %-5s %-20s%n", "Mot", "Lettre", "Categorie");
                System.out.println("-".repeat(45));
                while (rs.next()) {
                    System.out.printf("%-15s %-5s %-20s%n", 
                        rs.getString("word"), 
                        rs.getString("letter"), 
                        rs.getString("category"));
                }
            }
            
            System.out.println("\n" + "=".repeat(60) + "\n");
            
            // Afficher les sessions
            System.out.println("🎮 SESSIONS DE JEU:");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT * FROM game_sessions ORDER BY start_time DESC LIMIT 10")) {
                System.out.printf("%-5s %-15s %-5s %-20s %-20s%n", 
                    "ID", "Joueur", "Lettre", "Debut", "Fin");
                System.out.println("-".repeat(70));
                while (rs.next()) {
                    System.out.printf("%-5d %-15s %-5s %-20s %-20s%n", 
                        rs.getInt("id"), 
                        rs.getString("player_name"), 
                        rs.getString("letter"),
                        rs.getString("start_time") != null ? rs.getString("start_time").substring(0, 16) : "N/A",
                        rs.getString("end_time") != null ? rs.getString("end_time").substring(0, 16) : "N/A");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
