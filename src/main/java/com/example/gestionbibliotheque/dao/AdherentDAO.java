package com.example.gestionbibliotheque.dao;

import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Emprunt;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdherentDAO {

    private static final Logger logger = Logger.getLogger(AdherentDAO.class.getName());
    private final DatabaseConnection dbConnection;
    private EmpruntDAO empruntDAO;
    private final UtilisateurDAO utilisateurDAO; // AJOUTER CETTE LIGNE

    public AdherentDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.utilisateurDAO = new UtilisateurDAO(); // INITIALISER
    }

    // Setter pour injection (optionnel)
    public void setEmpruntDAO(EmpruntDAO empruntDAO) {
        this.empruntDAO = empruntDAO;
    }

    // Getter lazy pour empruntDAO
    private EmpruntDAO getEmpruntDAO() {
        if (empruntDAO == null) {
            empruntDAO = new EmpruntDAO();
            // Important : éviter qu'EmpruntDAO ne crée un AdherentDAO
        }
        return empruntDAO;
    }

    // AJOUTER CETTE MÉTHODE QUI MANQUE
    public Adherent findById(int id) {
        return (Adherent) utilisateurDAO.findById(id);
    }

    // AJOUTER CETTE MÉTHODE
    public List<Adherent> findAll() {
        List<Adherent> adherents = new ArrayList<>();
        String sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                "FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "WHERE u.role = 'ADHERENT' " +
                "ORDER BY a.numero_adherent";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                adherents.add(mapResultSetToAdherent(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des adhérents", e);
        }

        return adherents;
    }

    // AJOUTER CETTE MÉTHODE
    public boolean save(Adherent adherent) {
        // Sauvegarder d'abord l'utilisateur
        int userId = utilisateurDAO.save(adherent);
        if (userId <= 0) return false;

        // Puis sauvegarder les détails spécifiques
        String sql = "INSERT INTO adherents (id, numero_adherent, telephone, adresse, " +
                "date_inscription, date_expiration, penalites_impayees) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, adherent.getNumeroAdherent());
            pstmt.setString(3, adherent.getTelephone());
            pstmt.setString(4, adherent.getAdresse());
            pstmt.setDate(5, Date.valueOf(adherent.getDateInscription()));
            pstmt.setDate(6, Date.valueOf(adherent.getDateExpiration()));
            pstmt.setDouble(7, adherent.getPenalitesImpayees());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la sauvegarde de l'adhérent", e);
            return false;
        }
    }

    // AJOUTER CETTE MÉTHODE
    public boolean update(Adherent adherent) {
        // Mettre à jour l'utilisateur de base
        boolean userUpdated = utilisateurDAO.update(adherent);
        if (!userUpdated) return false;

        // Mettre à jour les détails spécifiques
        String sql = "UPDATE adherents SET telephone = ?, adresse = ?, " +
                "penalites_impayees = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, adherent.getTelephone());
            pstmt.setString(2, adherent.getAdresse());
            pstmt.setDouble(3, adherent.getPenalitesImpayees());
            pstmt.setInt(4, adherent.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour de l'adhérent", e);
            return false;
        }
    }

    // AJOUTER CETTE MÉTHODE
    public boolean delete(int id) {
        return utilisateurDAO.delete(id);
    }

    // AJOUTER CETTE MÉTHODE
    public boolean deactivate(int id) {
        return utilisateurDAO.deactivate(id);
    }

    // Méthodes spécifiques aux adhérents

    public Adherent findByNumero(String numero) {
        String sql = "SELECT u.* FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "WHERE a.numero_adherent = ? AND u.actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, numero);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return (Adherent) mapResultSetToAdherent(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par numéro", e);
        }

        return null;
    }

    public List<Adherent> findAllActive() {
        List<Adherent> adherents = new ArrayList<>();
        String sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                "FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "WHERE u.role = 'ADHERENT' AND u.actif = TRUE " +
                "ORDER BY a.numero_adherent";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                adherents.add(mapResultSetToAdherent(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des adhérents actifs", e);
        }

        return adherents;
    }

    public List<Adherent> findWithOverdueLoans() {
        List<Adherent> adherents = new ArrayList<>();
        String sql = "SELECT DISTINCT u.* FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "JOIN emprunts e ON u.id = e.adherent_id " +
                "WHERE e.date_retour_effectif IS NULL " +
                "AND e.date_retour_prevue < CURDATE() " +
                "AND u.actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                adherents.add(mapResultSetToAdherent(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des adhérents avec retards", e);
        }

        return adherents;
    }

    public List<Adherent> findWithUnpaidPenalties() {
        List<Adherent> adherents = new ArrayList<>();
        String sql = "SELECT u.* FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "WHERE a.penalites_impayees > 0 " +
                "AND u.actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                adherents.add(mapResultSetToAdherent(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des adhérents avec pénalités", e);
        }

        return adherents;
    }

    public List<Adherent> findExpiringSoon(int days) {
        List<Adherent> adherents = new ArrayList<>();
        String sql = "SELECT u.* FROM utilisateurs u " +
                "JOIN adherents a ON u.id = a.id " +
                "WHERE a.date_expiration BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                "AND u.actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, days);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                adherents.add(mapResultSetToAdherent(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des adhérents expirant bientôt", e);
        }

        return adherents;
    }

    public boolean renewMembership(int adherentId) {
        String sql = "UPDATE adherents SET date_expiration = DATE_ADD(date_expiration, INTERVAL 1 YEAR) WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Adhésion renouvelée pour l'adhérent: " + adherentId);
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du renouvellement de l'adhésion", e);
        }

        return false;
    }

    public boolean updatePenalties(int adherentId, double amount) {
        String sql = "UPDATE adherents SET penalites_impayees = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, amount);
            pstmt.setInt(2, adherentId);
            int affectedRows = pstmt.executeUpdate();

            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour des pénalités", e);
            return false;
        }
    }

    public boolean hasActiveLoans(int adherentId) {
        String sql = "SELECT COUNT(*) as total FROM emprunts " +
                "WHERE adherent_id = ? AND date_retour_effectif IS NULL";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la vérification des emprunts actifs", e);
        }

        return false;
    }

    public int countActiveLoans(int adherentId) {
        String sql = "SELECT COUNT(*) as total FROM emprunts " +
                "WHERE adherent_id = ? AND date_retour_effectif IS NULL";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des emprunts actifs", e);
        }

        return 0;
    }

    public List<Emprunt> getBorrowingHistory(int adherentId) {
        return empruntDAO.findByAdherent(adherentId);
    }

    public List<Adherent> search(String criteria, String value) {
        List<Adherent> resultats = new ArrayList<>();
        String sql = "";

        switch (criteria) {
            case "Numéro":
                sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                        "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                        "FROM utilisateurs u JOIN adherents a ON u.id = a.id " +
                        "WHERE a.numero_adherent LIKE ? AND u.actif = TRUE";
                break;
            case "Nom":
                sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                        "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                        "FROM utilisateurs u JOIN adherents a ON u.id = a.id " +
                        "WHERE u.nom LIKE ? AND u.actif = TRUE";
                break;
            case "Prénom":
                sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                        "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                        "FROM utilisateurs u JOIN adherents a ON u.id = a.id " +
                        "WHERE u.prenom LIKE ? AND u.actif = TRUE";
                break;
            case "Email":
                sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                        "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                        "FROM utilisateurs u JOIN adherents a ON u.id = a.id " +
                        "WHERE u.email LIKE ? AND u.actif = TRUE";
                break;
            case "Téléphone":
                sql = "SELECT u.*, a.numero_adherent, a.telephone, a.adresse, " +
                        "a.date_inscription, a.date_expiration, a.penalites_impayees " +
                        "FROM utilisateurs u JOIN adherents a ON u.id = a.id " +
                        "WHERE a.telephone LIKE ? AND u.actif = TRUE";
                break;
            default:
                return findAllActive();
        }

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + value + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    resultats.add(mapResultSetToAdherent(rs));
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche d'adhérents", e);
        }

        return resultats;
    }

    // Méthode utilitaire pour mapper un ResultSet à un Adherent
    private Adherent mapResultSetToAdherent(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");

        // Créer l'adhérent de base
        Adherent adherent = new Adherent(nom, prenom, email, "", "");
        adherent.setId(id);
        adherent.setActif(rs.getBoolean("actif"));
        adherent.setDateCreation(rs.getDate("date_creation").toLocalDate());

        // Charger les détails spécifiques
        //loadAdherentDetails(adherent, id);

        // Charger les emprunts en cours
        //loadCurrentLoans(adherent, id);

        adherent.setNumeroAdherent(rs.getString("numero_adherent"));
        adherent.setTelephone(rs.getString("telephone"));
        adherent.setAdresse(rs.getString("adresse"));

        // Ces colonnes doivent être dans la requête SQL
        Date dateInscription = rs.getDate("date_inscription");
        Date dateExpiration = rs.getDate("date_expiration");

        if (dateInscription != null) {
            adherent.setDateInscription(dateInscription.toLocalDate());
        }
        if (dateExpiration != null) {
            adherent.setDateExpiration(dateExpiration.toLocalDate());
        }

        adherent.setPenalitesImpayees(rs.getDouble("penalites_impayees"));

        // Générer le numéro d'adhérent
        adherent.genererNumeroAdherent();

        return adherent;
    }

    private void loadAdherentDetails(Adherent adherent, int userId) throws SQLException {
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
        }
    }

    private void loadCurrentLoans(Adherent adherent, int userId) {
        List<Emprunt> emprunts = getEmpruntDAO().findActiveByAdherent(userId);
        adherent.getEmpruntsEnCours().clear();
        adherent.getEmpruntsEnCours().addAll(emprunts);
    }


    // Statistiques

    public int countTotal() {
        String sql = "SELECT COUNT(*) as total FROM utilisateurs WHERE role = 'ADHERENT' AND actif = TRUE";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage total des adhérents", e);
        }

        return 0;
    }

    public int countNewThisMonth() {
        String sql = "SELECT COUNT(*) as total FROM adherents " +
                "WHERE MONTH(date_inscription) = MONTH(CURDATE()) " +
                "AND YEAR(date_inscription) = YEAR(CURDATE())";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des nouveaux adhérents", e);
        }

        return 0;
    }

    public int countExpiringThisMonth() {
        String sql = "SELECT COUNT(*) as total FROM adherents " +
                "WHERE MONTH(date_expiration) = MONTH(CURDATE()) " +
                "AND YEAR(date_expiration) = YEAR(CURDATE()) " +
                "AND date_expiration >= CURDATE()";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des adhérents expirant", e);
        }

        return 0;
    }

    public double getTotalUnpaidPenalties() {
        String sql = "SELECT SUM(penalites_impayees) as total FROM adherents";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du calcul des pénalités impayées", e);
        }

        return 0;
    }
}