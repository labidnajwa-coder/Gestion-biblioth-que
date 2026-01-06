package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.ReservationDAO;
import com.example.gestionbibliotheque.model.Reservation;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Livre;

import java.time.LocalDate;
import java.util.List;

public class ReservationService {

    private ReservationDAO reservationDAO;

    public ReservationService() {
        this.reservationDAO = new ReservationDAO();
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.findAll();
    }

    public List<Reservation> getReservationsActives() {
        return reservationDAO.findActive();
    }

    public List<Reservation> getReservationsByAdherent(int adherentId) {
        return reservationDAO.findByAdherent(adherentId);
    }

    public List<Reservation> getReservationsByLivre(int livreId) {
        return reservationDAO.findByLivre(livreId);
    }

    public Reservation creerReservation(Adherent adherent, Livre livre) {
        // Vérifier si le livre est disponible
        if (livre.estDisponible()) {
            throw new IllegalStateException("Le livre est disponible, pas besoin de réserver");
        }

        // Vérifier si l'adhérent a déjà réservé ce livre
        if (reservationDAO.hasActiveReservation(adherent.getId(), livre.getId())) {
            throw new IllegalStateException("L'adhérent a déjà réservé ce livre");
        }

        // Obtenir la prochaine position dans la file d'attente
        int position = reservationDAO.getNextPositionForBook(livre.getId());

        // Créer la réservation
        Reservation reservation = new Reservation(adherent, livre, position);

        // Sauvegarder
        int id = reservationDAO.save(reservation);
        if (id > 0) {
            reservation.setId(id);
            return reservation;
        }

        return null;
    }

    public boolean notifierReservation(int reservationId) {
        return reservationDAO.notifyReservation(reservationId);
    }

    public boolean annulerReservation(int reservationId) {
        return reservationDAO.cancelReservation(reservationId);
    }

    public boolean supprimerReservation(int reservationId) {
        return reservationDAO.delete(reservationId);
    }

    public List<Reservation> getReservationsExpirantBientot(int jours) {
        return reservationDAO.findExpiringSoon(jours);
    }

    public List<Reservation> getReservationsNotifieesNonRecuperees(int jours) {
        return reservationDAO.findNotifiedNotCollected(jours);
    }

    public Reservation getProchaineReservationPourLivre(int livreId) {
        return reservationDAO.findNextForBook(livreId);
    }

    // Statistiques
    public int getNombreTotalReservations() {
        return reservationDAO.countTotal();
    }

    public int getNombreReservationsActives() {
        return reservationDAO.countActive();
    }

    public int getNombreReservationsCeMois() {
        return reservationDAO.countThisMonth();
    }
}