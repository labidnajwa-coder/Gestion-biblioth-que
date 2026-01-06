package com.example.gestionbibliotheque.dao;

import com.example.gestionbibliotheque.model.Livre;
import com.example.gestionbibliotheque.model.Exemplaire;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LivreDAO {

    private static final Logger logger = Logger.getLogger(LivreDAO.class.getName());
    private final DatabaseConnection dbConnection;

    public LivreDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // CRUD pour Livres

    public Livre findById(int id) {
        String sql = "SELECT * FROM livres WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, id);
                return livre;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par ID", e);
        }

        return null;
    }

    public Livre findByISBN(String isbn) {
        String sql = "SELECT * FROM livres WHERE isbn = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                return livre;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par ISBN", e);
        }

        return null;
    }

    public List<Livre> findAll() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres ORDER BY titre, auteur";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de tous les livres", e);
        }

        return livres;
    }

    public List<Livre> findByTitle(String title) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE titre LIKE ? ORDER BY titre";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + title + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par titre", e);
        }

        return livres;
    }

    public List<Livre> findByAuthor(String author) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE auteur LIKE ? ORDER BY auteur, titre";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + author + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par auteur", e);
        }

        return livres;
    }

    public List<Livre> findByCategory(String category) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE categorie = ? ORDER BY titre";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par catégorie", e);
        }

        return livres;
    }

    public List<Livre> findAvailable() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT DISTINCT l.* FROM livres l " +
                "JOIN exemplaires e ON l.id = e.livre_id " +
                "WHERE e.disponible = TRUE " +
                "ORDER BY l.titre";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des livres disponibles", e);
        }

        return livres;
    }

    public int save(Livre livre) {
        String sql = "INSERT INTO livres (isbn, titre, auteur, editeur, annee_publication, categorie, classification, resume) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, livre.getIsbn());
            pstmt.setString(2, livre.getTitre());
            pstmt.setString(3, livre.getAuteur());
            pstmt.setString(4, livre.getEditeur());
            pstmt.setInt(5, livre.getAnneePublication());
            pstmt.setString(6, livre.getCategorie());
            pstmt.setString(7, livre.getClassification());
            pstmt.setString(8, livre.getResume());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        livre.setId(id);

                        // Sauvegarder les exemplaires
                        for (Exemplaire exemplaire : livre.getExemplaires()) {
                            saveExemplaire(exemplaire, id, conn);
                        }

                        logger.info("Livre créé avec ID: " + id);
                        return id;
                    }
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création du livre", e);
        }

        return -1;
    }

    public boolean update(Livre livre) {
        String sql = "UPDATE livres SET isbn = ?, titre = ?, auteur = ?, editeur = ?, " +
                "annee_publication = ?, categorie = ?, classification = ?, resume = ? " +
                "WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, livre.getIsbn());
            pstmt.setString(2, livre.getTitre());
            pstmt.setString(3, livre.getAuteur());
            pstmt.setString(4, livre.getEditeur());
            pstmt.setInt(5, livre.getAnneePublication());
            pstmt.setString(6, livre.getCategorie());
            pstmt.setString(7, livre.getClassification());
            pstmt.setString(8, livre.getResume());
            pstmt.setInt(9, livre.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Mettre à jour les exemplaires
                updateExemplaires(livre, conn);
                logger.info("Livre mis à jour: " + livre.getId());
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour du livre", e);
        }

        return false;
    }

    public boolean delete(int id) {
        // La suppression en cascade s'occupera des exemplaires
        String sql = "DELETE FROM livres WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Livre supprimé: " + id);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la suppression du livre", e);
            return false;
        }
    }

    // Méthodes pour les exemplaires

    private void saveExemplaire(Exemplaire exemplaire, int livreId, Connection conn) throws SQLException {
        String sql = "INSERT INTO exemplaires (livre_id, code_barres, etat, localisation, date_acquisition, prix_achat, disponible) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, livreId);
            pstmt.setString(2, exemplaire.getCodeBarres());
            pstmt.setString(3, exemplaire.getEtat());
            pstmt.setString(4, exemplaire.getLocalisation());
            pstmt.setDate(5, exemplaire.getDateAcquisition() != null ?
                    Date.valueOf(exemplaire.getDateAcquisition()) : null);
            pstmt.setDouble(6, exemplaire.getPrixAchat());
            pstmt.setBoolean(7, exemplaire.isDisponible());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    exemplaire.setId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void updateExemplaires(Livre livre, Connection conn) throws SQLException {
        // Pour simplifier, on supprime et recrée les exemplaires
        // En production, on ferait une mise à jour plus intelligente

        // Supprimer les anciens exemplaires
        String deleteSql = "DELETE FROM exemplaires WHERE livre_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
            pstmt.setInt(1, livre.getId());
            pstmt.executeUpdate();
        }

        // Recréer les exemplaires
        for (Exemplaire exemplaire : livre.getExemplaires()) {
            saveExemplaire(exemplaire, livre.getId(), conn);
        }
    }

    private void loadExemplaires(Livre livre, int livreId) {
        String sql = "SELECT * FROM exemplaires WHERE livre_id = ? ORDER BY code_barres";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, livreId);
            ResultSet rs = pstmt.executeQuery();

            List<Exemplaire> exemplaires = new ArrayList<>();
            while (rs.next()) {
                exemplaires.add(mapResultSetToExemplaire(rs));
            }

            livre.setExemplaires(exemplaires);

        } catch (SQLException e) {
            logger.log(Level.WARNING, "Erreur lors du chargement des exemplaires", e);
        }
    }

    public Exemplaire findExemplaireByCode(String codeBarres) {
        String sql = "SELECT e.*, l.* FROM exemplaires e " +
                "JOIN livres l ON e.livre_id = l.id " +
                "WHERE e.code_barres = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codeBarres);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Exemplaire exemplaire = mapResultSetToExemplaire(rs);

                // Associer le livre
                Livre livre = mapResultSetToLivre(rs);
                // Note: L'exemplaire n'a pas de référence directe au livre dans notre modèle
                // Si nécessaire, vous pouvez ajouter cette relation

                return exemplaire;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche d'exemplaire par code", e);
        }

        return null;
    }

    public boolean updateExemplaire(Exemplaire exemplaire) {
        String sql = "UPDATE exemplaires SET etat = ?, localisation = ?, disponible = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, exemplaire.getEtat());
            pstmt.setString(2, exemplaire.getLocalisation());
            pstmt.setBoolean(3, exemplaire.isDisponible());
            pstmt.setInt(4, exemplaire.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour de l'exemplaire", e);
            return false;
        }
    }

    public boolean addExemplaire(Exemplaire exemplaire, int livreId) {
        String sql = "INSERT INTO exemplaires (livre_id, code_barres, etat, localisation, date_acquisition, prix_achat, disponible) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, livreId);
            pstmt.setString(2, exemplaire.getCodeBarres());
            pstmt.setString(3, exemplaire.getEtat());
            pstmt.setString(4, exemplaire.getLocalisation());
            pstmt.setDate(5, exemplaire.getDateAcquisition() != null ?
                    Date.valueOf(exemplaire.getDateAcquisition()) : null);
            pstmt.setDouble(6, exemplaire.getPrixAchat());
            pstmt.setBoolean(7, exemplaire.isDisponible());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        exemplaire.setId(generatedKeys.getInt(1));
                        logger.info("Exemplaire ajouté avec ID: " + exemplaire.getId());
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'ajout de l'exemplaire", e);
        }

        return false;
    }

    public boolean removeExemplaire(int exemplaireId) {
        String sql = "DELETE FROM exemplaires WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, exemplaireId);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Exemplaire supprimé: " + exemplaireId);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la suppression de l'exemplaire", e);
            return false;
        }
    }

    // Méthodes de recherche avancée

    public List<Livre> search(String criteria, String value) {
        List<Livre> livres = new ArrayList<>();
        String sql = "";

        switch (criteria) {
            case "Titre":
                sql = "SELECT * FROM livres WHERE titre LIKE ? ORDER BY titre";
                break;
            case "Auteur":
                sql = "SELECT * FROM livres WHERE auteur LIKE ? ORDER BY auteur, titre";
                break;
            case "ISBN":
                sql = "SELECT * FROM livres WHERE isbn LIKE ? ORDER BY isbn";
                break;
            case "Catégorie":
                sql = "SELECT * FROM livres WHERE categorie LIKE ? ORDER BY categorie, titre";
                break;
            case "Éditeur":
                sql = "SELECT * FROM livres WHERE editeur LIKE ? ORDER BY editeur, titre";
                break;
            default:
                return findAll();
        }

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + value + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche de livres", e);
        }

        return livres;
    }

    public List<Livre> searchMultiCriteria(String titre, String auteur, String categorie, String isbn) {
        List<Livre> livres = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM livres WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (titre != null && !titre.isEmpty()) {
            sqlBuilder.append(" AND titre LIKE ?");
            params.add("%" + titre + "%");
        }
        if (auteur != null && !auteur.isEmpty()) {
            sqlBuilder.append(" AND auteur LIKE ?");
            params.add("%" + auteur + "%");
        }
        if (categorie != null && !categorie.isEmpty()) {
            sqlBuilder.append(" AND categorie LIKE ?");
            params.add("%" + categorie + "%");
        }
        if (isbn != null && !isbn.isEmpty()) {
            sqlBuilder.append(" AND isbn LIKE ?");
            params.add("%" + isbn + "%");
        }

        sqlBuilder.append(" ORDER BY titre, auteur");

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = mapResultSetToLivre(rs);
                loadExemplaires(livre, livre.getId());
                livres.add(livre);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche multicritère", e);
        }

        return livres;
    }

    // Méthodes de mapping

    private Livre mapResultSetToLivre(ResultSet rs) throws SQLException {
        Livre livre = new Livre();
        livre.setId(rs.getInt("id"));
        livre.setIsbn(rs.getString("isbn"));
        livre.setTitre(rs.getString("titre"));
        livre.setAuteur(rs.getString("auteur"));
        livre.setEditeur(rs.getString("editeur"));
        livre.setAnneePublication(rs.getInt("annee_publication"));
        livre.setCategorie(rs.getString("categorie"));
        livre.setClassification(rs.getString("classification"));
        livre.setResume(rs.getString("resume"));
        return livre;
    }

    private Exemplaire mapResultSetToExemplaire(ResultSet rs) throws SQLException {
        Exemplaire exemplaire = new Exemplaire();
        exemplaire.setId(rs.getInt("id"));
        exemplaire.setCodeBarres(rs.getString("code_barres"));
        exemplaire.setEtat(rs.getString("etat"));
        exemplaire.setLocalisation(rs.getString("localisation"));
        exemplaire.setDateAcquisition(rs.getDate("date_acquisition") != null ?
                rs.getDate("date_acquisition").toLocalDate() : null);
        exemplaire.setPrixAchat(rs.getDouble("prix_achat"));
        exemplaire.setDisponible(rs.getBoolean("disponible"));
        return exemplaire;
    }

    // Statistiques

    public int countTotal() {
        String sql = "SELECT COUNT(*) as total FROM livres";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage total des livres", e);
        }

        return 0;
    }

    public int countExemplairesTotal() {
        String sql = "SELECT COUNT(*) as total FROM exemplaires";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage total des exemplaires", e);
        }

        return 0;
    }

    public int countExemplairesDisponibles() {
        String sql = "SELECT COUNT(*) as total FROM exemplaires WHERE disponible = TRUE";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des exemplaires disponibles", e);
        }

        return 0;
    }

    public List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT categorie FROM livres WHERE categorie IS NOT NULL ORDER BY categorie";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(rs.getString("categorie"));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des catégories", e);
        }

        return categories;
    }

    public List<String> getEditeurs() {
        List<String> editeurs = new ArrayList<>();
        String sql = "SELECT DISTINCT editeur FROM livres WHERE editeur IS NOT NULL ORDER BY editeur";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                editeurs.add(rs.getString("editeur"));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des éditeurs", e);
        }

        return editeurs;
    }
}
