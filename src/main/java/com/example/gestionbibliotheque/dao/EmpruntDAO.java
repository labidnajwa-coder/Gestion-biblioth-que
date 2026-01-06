package com.example.gestionbibliotheque.dao;

import com.example.gestionbibliotheque.model.Emprunt;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Exemplaire;
import com.example.gestionbibliotheque.model.Livre;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmpruntDAO {

    private static final Logger logger = Logger.getLogger(EmpruntDAO.class.getName());
    private final DatabaseConnection dbConnection;
    private AdherentDAO adherentDAO;
    private final LivreDAO livreDAO;

    public EmpruntDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
       // this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
    }

    // Getter lazy pour adherentDAO
    private AdherentDAO getAdherentDAO() {
        if (adherentDAO == null) {
            adherentDAO = new AdherentDAO();
            // Important : éviter que AdherentDAO ne crée un EmpruntDAO
            adherentDAO.setEmpruntDAO(null); // ou utiliser une autre stratégie
        }
        return adherentDAO;
    }
    // CRUD Operations

    public Emprunt findById(int id) {
        String sql = "SELECT * FROM emprunts WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmprunt(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par ID", e);
        }

        return null;
    }

    public List<Emprunt> findAll() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts ORDER BY date_emprunt DESC";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de tous les emprunts", e);
        }

        return emprunts;
    }

    public List<Emprunt> findAllActive() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE date_retour_effectif IS NULL ORDER BY date_retour_prevue";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des emprunts actifs", e);
        }

        return emprunts;
    }

    public List<Emprunt> findOverdue() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE date_retour_effectif IS NULL " +
                "AND date_retour_prevue < CURDATE() ORDER BY date_retour_prevue";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des emprunts en retard", e);
        }

        return emprunts;
    }

    public List<Emprunt> findByAdherent(int adherentId) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE adherent_id = ? ORDER BY date_emprunt DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par adhérent", e);
        }

        return emprunts;
    }

    public List<Emprunt> findActiveByAdherent(int adherentId) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE adherent_id = ? AND date_retour_effectif IS NULL " +
                "ORDER BY date_retour_prevue";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des emprunts actifs par adhérent", e);
        }

        return emprunts;
    }

    public Emprunt findActiveByExemplaireCode(String codeBarres) {
        String sql = "SELECT e.* FROM emprunts e " +
                "JOIN exemplaires ex ON e.exemplaire_id = ex.id " +
                "WHERE ex.code_barres = ? AND e.date_retour_effectif IS NULL";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codeBarres);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmprunt(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche d'emprunt actif par code", e);
        }

        return null;
    }

    public int save(Emprunt emprunt) {
        String sql = "INSERT INTO emprunts (adherent_id, exemplaire_id, date_emprunt, date_retour_prevue, " +
                "date_retour_effectif, prolonge, penalite) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, emprunt.getAdherent().getId());
            pstmt.setInt(2, emprunt.getExemplaire().getId());
            pstmt.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
            pstmt.setDate(4, Date.valueOf(emprunt.getDateRetourPrevu()));
            pstmt.setDate(5, emprunt.getDateRetourEffectif() != null ?
                    Date.valueOf(emprunt.getDateRetourEffectif()) : null);
            pstmt.setBoolean(6, emprunt.isProlonge());
            pstmt.setDouble(7, emprunt.getPenalite());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        emprunt.setId(id);
                        logger.info("Emprunt créé avec ID: " + id);
                        return id;
                    }
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création de l'emprunt", e);
        }

        return -1;
    }

    public boolean update(Emprunt emprunt) {
        String sql = "UPDATE emprunts SET date_retour_prevue = ?, date_retour_effectif = ?, " +
                "prolonge = ?, penalite = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(emprunt.getDateRetourPrevu()));
            pstmt.setDate(2, emprunt.getDateRetourEffectif() != null ?
                    Date.valueOf(emprunt.getDateRetourEffectif()) : null);
            pstmt.setBoolean(3, emprunt.isProlonge());
            pstmt.setDouble(4, emprunt.getPenalite());
            pstmt.setInt(5, emprunt.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Emprunt mis à jour: " + emprunt.getId());
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour de l'emprunt", e);
        }

        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM emprunts WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Emprunt supprimé: " + id);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la suppression de l'emprunt", e);
            return false;
        }
    }

    // Méthodes spécifiques

    public boolean isAlreadyBorrowed(int adherentId, int livreId) {
        String sql = "SELECT COUNT(*) as total FROM emprunts e " +
                "JOIN exemplaires ex ON e.exemplaire_id = ex.id " +
                "WHERE e.adherent_id = ? AND ex.livre_id = ? AND e.date_retour_effectif IS NULL";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            pstmt.setInt(2, livreId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la vérification d'emprunt existant", e);
        }

        return false;
    }

    public boolean hasReservationsForBook(int livreId) {
        String sql = "SELECT COUNT(*) as total FROM reservations " +
                "WHERE livre_id = ? AND statut = 'EN_ATTENTE' AND date_expiration > CURDATE()";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, livreId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la vérification des réservations", e);
        }

        return false;
    }

    public boolean savePenalite(int empruntId, double montant, String motif) {
        String sql = "INSERT INTO penalites (emprunt_id, montant, date_creation, motif) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, empruntId);
            pstmt.setDouble(2, montant);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.setString(4, motif);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la sauvegarde de la pénalité", e);
            return false;
        }
    }

    // Recherche avancée

    public List<Emprunt> searchByPeriod(LocalDate dateDebut, LocalDate dateFin) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE date_emprunt BETWEEN ? AND ? ORDER BY date_emprunt DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(dateDebut));
            pstmt.setDate(2, Date.valueOf(dateFin));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par période", e);
        }

        return emprunts;
    }

    public List<Emprunt> searchByBookTitle(String titre) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT e.* FROM emprunts e " +
                "JOIN exemplaires ex ON e.exemplaire_id = ex.id " +
                "JOIN livres l ON ex.livre_id = l.id " +
                "WHERE l.titre LIKE ? ORDER BY e.date_emprunt DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + titre + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par titre de livre", e);
        }

        return emprunts;
    }

    // Méthode de mapping

    private Emprunt mapResultSetToEmprunt(ResultSet rs) throws SQLException {
        Emprunt emprunt = new Emprunt(); // Utiliser le constructeur par défaut

        emprunt.setId(rs.getInt("id"));
        emprunt.setDateEmprunt(rs.getDate("date_emprunt").toLocalDate());
        emprunt.setDateRetourPrevu(rs.getDate("date_retour_prevue").toLocalDate());

        if (rs.getDate("date_retour_effectif") != null) {
            emprunt.setDateRetourEffectif(rs.getDate("date_retour_effectif").toLocalDate());
        }

        emprunt.setProlonge(rs.getBoolean("prolonge"));
        emprunt.setPenalite(rs.getDouble("penalite"));

        // Déterminer le statut
        if (emprunt.getDateRetourEffectif() != null) {
            emprunt.setStatut("RETOURNE");
        } else if (LocalDate.now().isAfter(emprunt.getDateRetourPrevu())) {
            emprunt.setStatut("EN_RETARD");
        } else {
            emprunt.setStatut("EN_COURS");
        }

        // Charger l'adhérent
        int adherentId = rs.getInt("adherent_id");
        Adherent adherent = getAdherentDAO().findById(adherentId); // Cette méthode existe maintenant
        emprunt.setAdherent(adherent);

        // Charger l'exemplaire
        int exemplaireId = rs.getInt("exemplaire_id");
        Exemplaire exemplaire = findExemplaireById(exemplaireId);
        emprunt.setExemplaire(exemplaire);

        return emprunt;
    }

    private Exemplaire findExemplaireById(int exemplaireId) {
        // Cette méthode devrait être dans LivreDAO
        // Pour l'instant, on fait une requête directe
        String sql = "SELECT ex.*, l.* FROM exemplaires ex " +
                "JOIN livres l ON ex.livre_id = l.id " +
                "WHERE ex.id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, exemplaireId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Exemplaire exemplaire = new Exemplaire();
                exemplaire.setId(rs.getInt("id"));
                exemplaire.setCodeBarres(rs.getString("code_barres"));
                exemplaire.setEtat(rs.getString("etat"));
                exemplaire.setLocalisation(rs.getString("localisation"));
                exemplaire.setDateAcquisition(rs.getDate("date_acquisition") != null ?
                        rs.getDate("date_acquisition").toLocalDate() : null);
                exemplaire.setPrixAchat(rs.getDouble("prix_achat"));
                exemplaire.setDisponible(rs.getBoolean("disponible"));

                // Créer le livre associé
                Livre livre = new Livre();
                livre.setId(rs.getInt("livre_id"));
                livre.setIsbn(rs.getString("isbn"));
                livre.setTitre(rs.getString("titre"));
                livre.setAuteur(rs.getString("auteur"));
                livre.setEditeur(rs.getString("editeur"));
                livre.setAnneePublication(rs.getInt("annee_publication"));
                livre.setCategorie(rs.getString("categorie"));

                // Associer le livre à l'exemplaire (si votre modèle le permet)
                // exemplaire.setLivre(livre);

                return exemplaire;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche d'exemplaire", e);
        }

        return null;
    }

    // Statistiques

    public int countTotal() {
        String sql = "SELECT COUNT(*) as total FROM emprunts";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage total des emprunts", e);
        }

        return 0;
    }

    public int countActive() {
        String sql = "SELECT COUNT(*) as total FROM emprunts WHERE date_retour_effectif IS NULL";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des emprunts actifs", e);
        }

        return 0;
    }

    public int countOverdue() {
        String sql = "SELECT COUNT(*) as total FROM emprunts WHERE date_retour_effectif IS NULL " +
                "AND date_retour_prevue < CURDATE()";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des emprunts en retard", e);
        }

        return 0;
    }

    public int countThisMonth() {
        String sql = "SELECT COUNT(*) as total FROM emprunts " +
                "WHERE MONTH(date_emprunt) = MONTH(CURDATE()) " +
                "AND YEAR(date_emprunt) = YEAR(CURDATE())";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des emprunts du mois", e);
        }

        return 0;
    }

    public double getTotalPenalties() {
        String sql = "SELECT SUM(penalite) as total FROM emprunts";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du calcul des pénalités totales", e);
        }

        return 0;
    }

    public List<Object[]> getMostBorrowedBooks(int limit) {
        List<Object[]> resultats = new ArrayList<>();
        String sql = "SELECT l.titre, l.auteur, COUNT(e.id) as nb_emprunts " +
                "FROM emprunts em " +
                "JOIN exemplaires ex ON em.exemplaire_id = ex.id " +
                "JOIN livres l ON ex.livre_id = l.id " +
                "GROUP BY l.id, l.titre, l.auteur " +
                "ORDER BY nb_emprunts DESC " +
                "LIMIT ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[3];
                row[0] = rs.getString("titre");
                row[1] = rs.getString("auteur");
                row[2] = rs.getInt("nb_emprunts");
                resultats.add(row);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des livres les plus empruntés", e);
        }

        return resultats;
    }
}