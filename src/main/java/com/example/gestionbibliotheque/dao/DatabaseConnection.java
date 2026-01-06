package com.example.gestionbibliotheque.dao;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url;
    private String username;
    private String password;

    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());

    private DatabaseConnection() {
        loadConfiguration();
        initializeConnection();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void loadConfiguration() {
        try {
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties");

            if (input != null) {
                props.load(input);
                url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/gestion_bibliotheque");
                username = props.getProperty("db.username", "root");
                password = props.getProperty("db.password", "");
            } else {
                // Valeurs par défaut pour développement
                url = "jdbc:mysql://localhost:3306/gestion_bibliotheque?useSSL=false&serverTimezone=UTC";
                username = "root";
                password = "";
                logger.warning("Fichier database.properties non trouvé, utilisation des valeurs par défaut");
            }

            logger.info("Configuration DB chargée - URL: " + url);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erreur de chargement de configuration", e);
            throw new RuntimeException("Impossible de charger la configuration de la base de données", e);
        }
    }

    private void initializeConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("Driver MySQL chargé avec succès");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "Driver MySQL non trouvé", e);
            throw new RuntimeException("Driver MySQL non trouvé", e);
        }
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(url, username, password);
                logger.info("✅ Connexion à la base de données établie");

                // Test de la connexion
                if (!connection.isValid(5)) {
                    throw new SQLException("Connexion à la base de données invalide");
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "❌ Erreur de connexion à la base de données", e);
                logger.severe("URL: " + url);
                logger.severe("Utilisateur: " + username);

                // Mode développement - créer une base de données temporaire
                logger.warning("Mode développement: tentative de création de la base de données...");
                createDatabaseIfNotExists();

                // Réessayer la connexion
                connection = DriverManager.getConnection(url, username, password);
            }
        }
        return connection;
    }

    private void createDatabaseIfNotExists() {
        try {
            // Connexion sans base de données spécifique
            String baseUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
            Connection tempConn = DriverManager.getConnection(baseUrl, username, password);

            Statement stmt = tempConn.createStatement();

            // Créer la base de données
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS gestion_bibliotheque");
            logger.info("Base de données 'gestion_bibliotheque' créée");

            // Utiliser la base de données
            stmt.executeUpdate("USE gestion_bibliotheque");

            // Créer les tables
            createTables(stmt);

            // Insérer les données de test
            insertTestData(stmt);

            stmt.close();
            tempConn.close();

            logger.info("Base de données initialisée avec succès");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création de la base de données", e);
            throw new RuntimeException("Impossible de créer la base de données", e);
        }
    }

    private void createTables(Statement stmt) throws SQLException {
        // Table utilisateurs
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS utilisateurs (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "nom VARCHAR(50) NOT NULL, " +
                "prenom VARCHAR(50) NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "mot_de_passe VARCHAR(255) NOT NULL, " +
                "role ENUM('ADMINISTRATEUR', 'BIBLIOTHECAIRE', 'ADHERENT') NOT NULL, " +
                "date_creation DATE NOT NULL, " +
                "actif BOOLEAN DEFAULT TRUE, " +
                "token_reset VARCHAR(100), " +
                "token_expiration DATETIME)");

        // Table adherents
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS adherents (" +
                "id INT PRIMARY KEY, " +
                "numero_adherent VARCHAR(20) UNIQUE NOT NULL, " +
                "telephone VARCHAR(20), " +
                "adresse TEXT, " +
                "date_inscription DATE NOT NULL, " +
                "date_expiration DATE NOT NULL, " +
                "penalites_impayees DECIMAL(10,2) DEFAULT 0, " +
                "FOREIGN KEY (id) REFERENCES utilisateurs(id) ON DELETE CASCADE)");

        // Table bibliothecaires
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bibliothecaires (" +
                "id INT PRIMARY KEY, " +
                "matricule VARCHAR(20) UNIQUE NOT NULL, " +
                "niveau_autorisation VARCHAR(20), " +
                "FOREIGN KEY (id) REFERENCES utilisateurs(id) ON DELETE CASCADE)");

        // Table livres
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS livres (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "isbn VARCHAR(20) UNIQUE NOT NULL, " +
                "titre VARCHAR(200) NOT NULL, " +
                "auteur VARCHAR(100) NOT NULL, " +
                "editeur VARCHAR(100), " +
                "annee_publication INT, " +
                "categorie VARCHAR(50), " +
                "classification VARCHAR(50), " +
                "resume TEXT)");

        // Table exemplaires
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS exemplaires (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "livre_id INT NOT NULL, " +
                "code_barres VARCHAR(50) UNIQUE NOT NULL, " +
                "etat ENUM('NEUF', 'BON', 'MOYEN', 'MAUVAIS') DEFAULT 'BON', " +
                "localisation VARCHAR(50), " +
                "date_acquisition DATE, " +
                "prix_achat DECIMAL(10,2), " +
                "disponible BOOLEAN DEFAULT TRUE, " +
                "FOREIGN KEY (livre_id) REFERENCES livres(id) ON DELETE CASCADE)");

        // Table emprunts
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS emprunts (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "adherent_id INT NOT NULL, " +
                "exemplaire_id INT NOT NULL, " +
                "date_emprunt DATE NOT NULL, " +
                "date_retour_prevue DATE NOT NULL, " +
                "date_retour_effectif DATE, " +
                "prolonge BOOLEAN DEFAULT FALSE, " +
                "penalite DECIMAL(10,2) DEFAULT 0, " +
                "FOREIGN KEY (adherent_id) REFERENCES adherents(id), " +
                "FOREIGN KEY (exemplaire_id) REFERENCES exemplaires(id))");

        // Table reservations
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS reservations (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "adherent_id INT NOT NULL, " +
                "livre_id INT NOT NULL, " +
                "date_reservation DATE NOT NULL, " +
                "date_expiration DATE NOT NULL, " +
                "position INT NOT NULL, " +
                "statut ENUM('EN_ATTENTE', 'NOTIFIEE', 'ANNULEE') DEFAULT 'EN_ATTENTE', " +
                "date_notification DATE, " +
                "FOREIGN KEY (adherent_id) REFERENCES adherents(id), " +
                "FOREIGN KEY (livre_id) REFERENCES livres(id))");

        // Table penalites
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS penalites (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "emprunt_id INT NOT NULL, " +
                "montant DECIMAL(10,2) NOT NULL, " +
                "date_creation DATE NOT NULL, " +
                "date_paiement DATE, " +
                "payee BOOLEAN DEFAULT FALSE, " +
                "motif VARCHAR(100), " +
                "FOREIGN KEY (emprunt_id) REFERENCES emprunts(id))");

        logger.info("Tables créées avec succès");
    }

    private void insertTestData(Statement stmt) throws SQLException {
        // Insérer utilisateurs de test
        stmt.executeUpdate("INSERT IGNORE INTO utilisateurs (id, nom, prenom, email, mot_de_passe, role, date_creation) VALUES " +
                "(1, 'Admin', 'System', 'admin@biblio.fr', SHA2('admin123', 256), 'ADMINISTRATEUR', CURDATE()), " +
                "(2, 'Dupont', 'Marie', 'biblio@biblio.fr', SHA2('biblio123', 256), 'BIBLIOTHECAIRE', CURDATE()), " +
                "(3, 'Martin', 'Pierre', 'adherent@biblio.fr', SHA2('adherent123', 256), 'ADHERENT', CURDATE()), " +
                "(4, 'Durand', 'Sophie', 'sophie@biblio.fr', SHA2('sophie123', 256), 'ADHERENT', CURDATE()), " +
                "(5, 'Leroy', 'Thomas', 'thomas@biblio.fr', SHA2('thomas123', 256), 'ADHERENT', CURDATE())");

        // Insérer adhérents
        stmt.executeUpdate("INSERT IGNORE INTO adherents (id, numero_adherent, telephone, adresse, date_inscription, date_expiration) VALUES " +
                "(3, 'ADH000001', '0612345678', '12 Rue de la Paix, Paris', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR)), " +
                "(4, 'ADH000002', '0623456789', '34 Avenue des Champs, Lyon', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR)), " +
                "(5, 'ADH000003', '0634567890', '56 Boulevard Central, Marseille', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR))");

        // Insérer bibliothécaire
        stmt.executeUpdate("INSERT IGNORE INTO bibliothecaires (id, matricule, niveau_autorisation) VALUES " +
                "(2, 'BIB001', 'NIVEAU_1')");

        // Insérer livres
        stmt.executeUpdate("INSERT IGNORE INTO livres (id, isbn, titre, auteur, editeur, annee_publication, categorie) VALUES " +
                "(1, '978-2-07-036002-4', 'Le Petit Prince', 'Antoine de Saint-Exupéry', 'Gallimard', 1943, 'Roman'), " +
                "(2, '978-2-253-00161-3', '1984', 'George Orwell', 'Pocket', 1949, 'Science-Fiction'), " +
                "(3, '978-2-07-041311-9', 'L''Étranger', 'Albert Camus', 'Gallimard', 1942, 'Roman'), " +
                "(4, '978-2-07-036822-8', 'Germinal', 'Émile Zola', 'Gallimard', 1885, 'Roman'), " +
                "(5, '978-2-07-042343-9', 'Harry Potter à l''école des sorciers', 'J.K. Rowling', 'Gallimard', 1997, 'Fantasy')");

        // Insérer exemplaires
        stmt.executeUpdate("INSERT IGNORE INTO exemplaires (livre_id, code_barres, etat, localisation, disponible) VALUES " +
                "(1, 'EX001', 'BON', 'Rayon A1', TRUE), " +
                "(1, 'EX002', 'NEUF', 'Rayon A1', TRUE), " +
                "(2, 'EX003', 'MOYEN', 'Rayon B2', TRUE), " +
                "(3, 'EX004', 'BON', 'Rayon C3', TRUE), " +
                "(4, 'EX005', 'MAUVAIS', 'Rayon D4', FALSE), " +
                "(5, 'EX006', 'NEUF', 'Rayon E5', TRUE)");

        // Insérer quelques emprunts de test
        stmt.executeUpdate("INSERT IGNORE INTO emprunts (adherent_id, exemplaire_id, date_emprunt, date_retour_prevue) VALUES " +
                "(3, 1, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 11 DAY)), " +
                "(4, 3, DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY))");

        logger.info("Données de test insérées avec succès");
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Connexion à la base de données fermée");
            }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Erreur lors de la fermeture de la connexion", e);
        }
    }

    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(5);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Test de connexion échoué", e);
            return false;
        }
    }

    public void executeUpdate(String sql) throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public ResultSet executeQuery(String sql) throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(sql);
    }
}
