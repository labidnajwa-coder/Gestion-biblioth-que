package com.example.gestionbibliotheque.dao;

import com.example.gestionbibliotheque.model.Reservation;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Livre;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReservationDAO {

    private static final Logger logger = Logger.getLogger(ReservationDAO.class.getName());
    private final DatabaseConnection dbConnection;
    private final AdherentDAO adherentDAO;
    private final LivreDAO livreDAO;

    public ReservationDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
    }

    // CRUD Operations

    public Reservation findById(int id) {
        String sql = "SELECT * FROM reservations WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToReservation(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par ID", e);
        }

        return null;
    }

    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY date_reservation DESC";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de toutes les réservations", e);
        }

        return reservations;
    }

    public List<Reservation> findActive() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE statut = 'EN_ATTENTE' AND date_expiration > CURDATE() " +
                "ORDER BY position, date_reservation";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération des réservations actives", e);
        }

        return reservations;
    }

    public List<Reservation> findByAdherent(int adherentId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE adherent_id = ? ORDER BY date_reservation DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par adhérent", e);
        }

        return reservations;
    }

    public List<Reservation> findByLivre(int livreId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE livre_id = ? AND statut = 'EN_ATTENTE' " +
                "ORDER BY position, date_reservation";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, livreId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche par livre", e);
        }

        return reservations;
    }

    public Reservation findNextForBook(int livreId) {
        String sql = "SELECT * FROM reservations WHERE livre_id = ? AND statut = 'EN_ATTENTE' " +
                "AND date_expiration > CURDATE() ORDER BY position LIMIT 1";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, livreId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToReservation(rs);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche de la prochaine réservation", e);
        }

        return null;
    }

    public int save(Reservation reservation) {
        String sql = "INSERT INTO reservations (adherent_id, livre_id, date_reservation, " +
                "date_expiration, position, statut) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, reservation.getAdherent().getId());
            pstmt.setInt(2, reservation.getLivre().getId());
            pstmt.setDate(3, Date.valueOf(reservation.getDateReservation()));
            pstmt.setDate(4, Date.valueOf(reservation.getDateExpiration()));
            pstmt.setInt(5, reservation.getPosition());
            pstmt.setString(6, reservation.getStatut());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        reservation.setId(id);
                        logger.info("Réservation créée avec ID: " + id);
                        return id;
                    }
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la création de la réservation", e);
        }

        return -1;
    }

    public boolean update(Reservation reservation) {
        String sql = "UPDATE reservations SET date_expiration = ?, position = ?, statut = ?, " +
                "date_notification = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(reservation.getDateExpiration()));
            pstmt.setInt(2, reservation.getPosition());
            pstmt.setString(3, reservation.getStatut());
            pstmt.setDate(4, reservation.getDateExpiration() != null ?
                    Date.valueOf(reservation.getDateExpiration()) : null);
            pstmt.setInt(5, reservation.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Réservation mise à jour: " + reservation.getId());
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la mise à jour de la réservation", e);
        }

        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reservations WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();

            logger.info("Réservation supprimée: " + id);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la suppression de la réservation", e);
            return false;
        }
    }

    // Méthodes spécifiques

    public int getNextPositionForBook(int livreId) {
        String sql = "SELECT MAX(position) as max_position FROM reservations " +
                "WHERE livre_id = ? AND statut = 'EN_ATTENTE'";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, livreId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int maxPosition = rs.getInt("max_position");
                return rs.wasNull() ? 1 : maxPosition + 1;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de la prochaine position", e);
        }

        return 1;
    }

    public boolean hasActiveReservation(int adherentId, int livreId) {
        String sql = "SELECT COUNT(*) as total FROM reservations " +
                "WHERE adherent_id = ? AND livre_id = ? AND statut = 'EN_ATTENTE' " +
                "AND date_expiration > CURDATE()";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adherentId);
            pstmt.setInt(2, livreId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la vérification de réservation active", e);
        }

        return false;
    }

    public boolean notifyReservation(int reservationId) {
        String sql = "UPDATE reservations SET statut = 'NOTIFIEE', date_notification = CURDATE() WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Réservation notifiée: " + reservationId);
                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la notification de la réservation", e);
        }

        return false;
    }

    public boolean cancelReservation(int reservationId) {
        String sql = "UPDATE reservations SET statut = 'ANNULEE' WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Réservation annulée: " + reservationId);

                // Réorganiser les positions pour ce livre
                reorganizePositions(getLivreIdForReservation(reservationId));

                return true;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'annulation de la réservation", e);
        }

        return false;
    }

    private int getLivreIdForReservation(int reservationId) {
        String sql = "SELECT livre_id FROM reservations WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("livre_id");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération du livre ID", e);
        }

        return -1;
    }

    private void reorganizePositions(int livreId) {
        List<Reservation> reservations = findByLivre(livreId);

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);

            String sql = "UPDATE reservations SET position = ? WHERE id = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                int newPosition = 1;
                for (Reservation res : reservations) {
                    if (res.getStatut().equals("EN_ATTENTE")) {
                        pstmt.setInt(1, newPosition);
                        pstmt.setInt(2, res.getId());
                        pstmt.addBatch();
                        newPosition++;
                    }
                }

                pstmt.executeBatch();
                conn.commit();

                logger.info("Positions réorganisées pour le livre: " + livreId);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la réorganisation des positions", e);
        }
    }

    public List<Reservation> findExpiringSoon(int days) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE statut = 'EN_ATTENTE' " +
                "AND date_expiration BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                "ORDER BY date_expiration";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, days);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des réservations expirant", e);
        }

        return reservations;
    }

    public List<Reservation> findNotifiedNotCollected(int days) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE statut = 'NOTIFIEE' " +
                "AND date_notification < DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                "ORDER BY date_notification";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, days);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la recherche des réservations non récupérées", e);
        }

        return reservations;
    }

    // Méthode de mapping

    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation(null, null, rs.getInt("position"));

        reservation.setId(rs.getInt("id"));
        reservation.setDateReservation(rs.getDate("date_reservation").toLocalDate());
        reservation.setDateExpiration(rs.getDate("date_expiration").toLocalDate());
        reservation.setStatut(rs.getString("statut"));

        if (rs.getDate("date_notification") != null) {
            // reservation.setDateNotification(rs.getDate("date_notification").toLocalDate());
        }

        // Charger l'adhérent
        int adherentId = rs.getInt("adherent_id");
        Adherent adherent = adherentDAO.findById(adherentId);
        reservation.setAdherent(adherent);

        // Charger le livre
        int livreId = rs.getInt("livre_id");
        Livre livre = livreDAO.findById(livreId);
        reservation.setLivre(livre);

        return reservation;
    }

    // Statistiques

    public int countTotal() {
        String sql = "SELECT COUNT(*) as total FROM reservations";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage total des réservations", e);
        }

        return 0;
    }

    public int countActive() {
        String sql = "SELECT COUNT(*) as total FROM reservations WHERE statut = 'EN_ATTENTE' " +
                "AND date_expiration > CURDATE()";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des réservations actives", e);
        }

        return 0;
    }

    public int countThisMonth() {
        String sql = "SELECT COUNT(*) as total FROM reservations " +
                "WHERE MONTH(date_reservation) = MONTH(CURDATE()) " +
                "AND YEAR(date_reservation) = YEAR(CURDATE())";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du comptage des réservations du mois", e);
        }

        return 0;
    }
}
