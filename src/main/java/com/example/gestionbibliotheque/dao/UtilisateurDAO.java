package com.example.gestionbibliotheque.dao;

import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Bibliothecaire;
import com.example.gestionbibliotheque.model.Administrateur;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UtilisateurDAO {

    private static final Logger logger = Logger.getLogger(UtilisateurDAO.class.getName());
    private final DatabaseConnection dbConnection;

    public UtilisateurDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // Méthode utilitaire pour mapper un ResultSet à un Utilisateur
    private Utilisateur mapResultSetToUtilisateur(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String role = rs.getString("role");
        LocalDate dateCreation = rs.getDate("date_creation").toLocalDate();
        boolean actif = rs.getBoolean("actif");

        // Créer l'utilisateur selon son rôle
        switch (role) {
            case "ADHERENT":
                Adherent adherent = loadAdherentDetails(id, nom, prenom, email, dateCreation, actif);
                adherent.setId(id);
                adherent.setActif(actif);
                adherent.setDateCreation(dateCreation);

                // Charger les détails spécifiques de l'adhérent
                loadAdherentDetails(adherent, id);
                return adherent;

            case "BIBLIOTHECAIRE":
                Bibliothecaire bibliothecaire = new Bibliothecaire(nom, prenom, email, "");
                bibliothecaire.setId(id);
                bibliothecaire.setActif(actif);
                bibliothecaire.setDateCreation(dateCreation);

                // Charger les détails spécifiques du bibliothécaire
                loadBibliothecaireDetails(bibliothecaire, id);
                return bibliothecaire;

            case "ADMINISTRATEUR":
                Administrateur administrateur = new Administrateur(nom, prenom, email);
                administrateur.setId(id);
                administrateur.setActif(actif);
                administrateur.setDateCreation(dateCreation);
                return administrateur;

            default:
                throw new IllegalArgumentException("Rôle inconnu: " + role);
        }
    }

    private Adherent loadAdherentDetails(int userId, String nom, String prenom, String email,
                                         LocalDate dateCreation, boolean actif) {
        String sql = "SELECT numero_adherent, telephone, adresse, date_inscription, date_expiration, penalites_impayees " +
                "FROM adherents WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String telephone = rs.getString("telephone");
                String adresse = rs.getString("adresse");

                Adherent adherent = new Adherent(nom, prenom, email, telephone, adresse);
                adherent.setId(userId);
                adherent.setActif(actif);
                adherent.setDateCreation(dateCreation);
                adherent.setNumeroAdherent(rs.getString("numero_adherent"));
                adherent.setDateInscription(rs.getDate("date_inscription").toLocalDate());
                adherent.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
                adherent.setPenalitesImpayees(rs.getDouble("penalites_impayees"));

                return adherent;
            }

        } catch (SQLException e) {
            logger.log(Level.WARNING, "Erreur lors du chargement des détails adhérent", e);
        }

        // Retourner un adhérent avec des valeurs par défaut si non trouvé
        Adherent adherent = new Adherent(nom, prenom, email, "", "");
        adherent.setId(userId);
        adherent.setActif(actif);
        adherent.setDateCreation(dateCreation);
        return adherent;
    }

    private void loadAdherentDetails(Adherent adherent, int userId) {
        String sql = "SELECT numero_adherent, telephone, adresse, date_inscription, date_expiration, penalites_impayees " +
                "FROM adherents WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                adherent.setNumeroAdherent(rs.getString("numero_adherent"));
                adherent.setTelephone(rs.getString("telephone"));
                adherent.setAdresse(rs.getString("adresse"));
                adherent.setDateInscription(rs.getDate("date_inscription").toLocalDate());
                adherent.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
                adherent.setPenalitesImpayees(rs.getDouble("penalites_impayees"));
            }

        } catch (SQLException e) {
            logger.log(Level.WARNING, "Erreur lors du chargement des détails adhérent", e);
        }
    }

    private void loadBibliothecaireDetails(Bibliothecaire bibliothecaire, int userId) {
        String sql = "SELECT matricule, niveau_autorisation FROM bibliothecaires WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                bibliothecaire.setMatricule(rs.getString("matricule"));
                bibliothecaire.setNiveauAutorisation(rs.getString("niveau_autorisation"));
            }

        } catch (SQLException e) {
            logger.log(Level.WARNING, "Erreur lors du chargement des détails bibliothécaire", e);
        }
    }

    // CRUD Operations

    public Utilisateur findById(int id) {
        String sql = "SELECT * FROM utilisateurs WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUtilisateur(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par ID", e);
        }

        return null;
    }

    public Utilisateur findByEmail(String email) {
        String sql = "SELECT * FROM utilisateurs WHERE email = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUtilisateur(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par email", e);
        }

        return null;
    }

    public Utilisateur findByEmailAndPassword(String email, String passwordHash) {
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND mot_de_passe = ? AND actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, passwordHash);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUtilisateur(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'authentification", e);
        }

        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom, prenom";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                utilisateurs.add(mapResultSetToUtilisateur(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de tous les utilisateurs", e);
        }

        return utilisateurs;
    }

    public List<Utilisateur> findByRole(String role) {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE role = ? ORDER BY nom, prenom";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                utilisateurs.add(mapResultSetToUtilisateur(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par rôle", e);
        }

        return utilisateurs;
    }

    public int save(Utilisateur utilisateur) {
        // Vérifier d'abord si l'email existe déjà
        if (emailExists(utilisateur.getEmail())) {
            logger.warning("❌ Email déjà existant: " + utilisateur.getEmail());
            return -1; // Retourner -1 pour indiquer l'échec
        }

        String sql = "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role, date_creation, actif) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getPrenom());
            pstmt.setString(3, utilisateur.getEmail());
            pstmt.setString(4, utilisateur.getMotDePasse());
            pstmt.setString(5, utilisateur.getRole());
            pstmt.setDate(6, Date.valueOf(utilisateur.getDateCreation()));
            pstmt.setBoolean(7, utilisateur.isActif());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        utilisateur.setId(id);

                        // Sauvegarder les détails spécifiques selon le rôle
                        saveSpecificDetails(utilisateur, id, conn);

                        logger.info("Utilisateur créé avec ID: " + id);
                        return id;
                    }
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création de l'utilisateur", e);
        }

        return -1;
    }

    // Ajouter cette méthode pour vérifier si l'email existe déjà
    private boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) as count FROM utilisateurs WHERE email = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la vérification de l'email", e);
        }

        return false;
    }

    private void saveSpecificDetails(Utilisateur utilisateur, int userId, Connection conn) throws SQLException {
        if (utilisateur instanceof Adherent adherent) {
            saveAdherentDetails(adherent, userId, conn);
        } else if (utilisateur instanceof Bibliothecaire bibliothecaire) {
            saveBibliothecaireDetails(bibliothecaire, userId, conn);
        }
    }

    private void saveAdherentDetails(Adherent adherent, int userId, Connection conn) throws SQLException {
        String sql = "INSERT INTO adherents (id, numero_adherent, telephone, adresse, date_inscription, date_expiration) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            // Générer un numéro d'adhérent si non défini
            String numeroAdherent = adherent.getNumeroAdherent();
            if (numeroAdherent == null || numeroAdherent.isEmpty()) {
                numeroAdherent = "ADH" + String.format("%06d", userId);
                adherent.setNumeroAdherent(numeroAdherent);
            }

            pstmt.setString(2, numeroAdherent);
            pstmt.setString(3, adherent.getTelephone());
            pstmt.setString(4, adherent.getAdresse());
            pstmt.setDate(5, Date.valueOf(adherent.getDateInscription()));
            pstmt.setDate(6, Date.valueOf(adherent.getDateExpiration()));
            pstmt.executeUpdate();
        }
    }

    private void saveBibliothecaireDetails(Bibliothecaire bibliothecaire, int userId, Connection conn) throws SQLException {
        String sql = "INSERT INTO bibliothecaires (id, matricule, niveau_autorisation) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, bibliothecaire.getMatricule()); // Utiliser getMatricule() au lieu de setMatricule()
            pstmt.setString(3, bibliothecaire.getNiveauAutorisation()); // Utiliser getNiveauAutorisation()
            pstmt.executeUpdate();
        }
    }

    public boolean update(Utilisateur utilisateur) {
        String sql = "UPDATE utilisateurs SET nom = ?, prenom = ?, email = ?, role = ?, actif = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getPrenom());
            pstmt.setString(3, utilisateur.getEmail());
            pstmt.setString(4, utilisateur.getRole());
            pstmt.setBoolean(5, utilisateur.isActif());
            pstmt.setInt(6, utilisateur.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Mettre à jour les détails spécifiques
                updateSpecificDetails(utilisateur, conn);
                logger.info("Utilisateur mis à jour: " + utilisateur.getId());
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour de l'utilisateur", e);
        }

        return false;
    }

    private void updateSpecificDetails(Utilisateur utilisateur, Connection conn) throws SQLException {
        if (utilisateur instanceof Adherent adherent) {
            updateAdherentDetails(adherent, conn);
        } else if (utilisateur instanceof Bibliothecaire bibliothecaire) {
            updateBibliothecaireDetails(bibliothecaire, conn);
        }
    }

    private void updateAdherentDetails(Adherent adherent, Connection conn) throws SQLException {
        String sql = "UPDATE adherents SET telephone = ?, adresse = ?, penalites_impayees = ? WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adherent.getTelephone());
            pstmt.setString(2, adherent.getAdresse());
            pstmt.setDouble(3, adherent.getPenalitesImpayees());
            pstmt.setInt(4, adherent.getId());
            pstmt.executeUpdate();
        }
    }

    private void updateBibliothecaireDetails(Bibliothecaire bibliothecaire, Connection conn) throws SQLException {
        String sql = "UPDATE bibliothecaires SET niveau_autorisation = ? WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bibliothecaire.getNiveauAutorisation());
            pstmt.setInt(2, bibliothecaire.getId());
            pstmt.executeUpdate();
        }
    }

    public boolean updatePassword(int userId, String newPasswordHash) {
        String sql = "UPDATE utilisateurs SET mot_de_passe = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour du mot de passe", e);
            return false;
        }
    }

    public boolean delete(int id) {
        // La suppression en cascade s'occupera des tables liées
        String sql = "DELETE FROM utilisateurs WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Utilisateur supprimé: " + id);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la suppression de l'utilisateur", e);
            return false;
        }
    }

    public boolean deactivate(int id) {
        String sql = "UPDATE utilisateurs SET actif = FALSE WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Utilisateur désactivé: " + id);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la désactivation de l'utilisateur", e);
            return false;
        }
    }

    // Méthodes pour la réinitialisation de mot de passe

    public void saveResetToken(String email, String token) {
        String sql = "UPDATE utilisateurs SET token_reset = ?, token_expiration = DATE_ADD(NOW(), INTERVAL 1 HOUR) WHERE email = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, token);
            pstmt.setString(2, email);
            pstmt.executeUpdate();

            logger.info("Token de réinitialisation sauvegardé pour: " + email);

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la sauvegarde du token", e);
        }
    }

    public String findEmailByToken(String token) {
        String sql = "SELECT email FROM utilisateurs WHERE token_reset = ? AND token_expiration > NOW()";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, token);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("email");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par token", e);
        }

        return null;
    }

    public boolean clearResetToken(String email) {
        String sql = "UPDATE utilisateurs SET token_reset = NULL, token_expiration = NULL WHERE email = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du nettoyage du token", e);
            return false;
        }
    }

    // Recherche avancée

    public List<Utilisateur> search(String criteria, String value) {
        List<Utilisateur> resultats = new ArrayList<>();
        String sql = "";

        switch (criteria) {
            case "nom":
                sql = "SELECT * FROM utilisateurs WHERE nom LIKE ? ORDER BY nom, prenom";
                break;
            case "prenom":
                sql = "SELECT * FROM utilisateurs WHERE prenom LIKE ? ORDER BY nom, prenom";
                break;
            case "email":
                sql = "SELECT * FROM utilisateurs WHERE email LIKE ? ORDER BY nom, prenom";
                break;
            case "role":
                sql = "SELECT * FROM utilisateurs WHERE role = ? ORDER BY nom, prenom";
                break;
            default:
                return resultats;
        }

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (criteria.equals("role")) {
                pstmt.setString(1, value);
            } else {
                pstmt.setString(1, "%" + value + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                resultats.add(mapResultSetToUtilisateur(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche", e);
        }

        return resultats;
    }

    // Statistiques

    public int countByRole(String role) {
        String sql = "SELECT COUNT(*) as total FROM utilisateurs WHERE role = ? AND actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage par rôle", e);
        }

        return 0;
    }

    public int countAllActive() {
        String sql = "SELECT COUNT(*) as total FROM utilisateurs WHERE actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des utilisateurs actifs", e);
        }

        return 0;
    }
}