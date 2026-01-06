package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.*;
import java.time.LocalDate;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

public class StatistiquesService {

    private AdherentDAO adherentDAO;
    private LivreDAO livreDAO;
    private EmpruntDAO empruntDAO;
    private ReservationDAO reservationDAO;

    public StatistiquesService() {
        this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
        this.empruntDAO = new EmpruntDAO();
        this.reservationDAO = new ReservationDAO();
    }

    // Statistiques générales
    public int getNombreTotalLivres() {
        return livreDAO.countTotal();
    }

    public int getNombreExemplairesTotal() {
        return livreDAO.countExemplairesTotal();
    }

    public int getNombreExemplairesDisponibles() {
        return livreDAO.countExemplairesDisponibles();
    }

    public int getNombreTotalAdherents() {
        return adherentDAO.countTotal();
    }

    public int getNombreNouveauxAdherents() {
        return adherentDAO.countNewThisMonth();
    }

    public int getNombreAdherentsExpirant() {
        return adherentDAO.countExpiringThisMonth();
    }

    public int getNombreEmpruntsActifs() {
        return empruntDAO.countActive();
    }

    public int getNombreRetards() {
        return empruntDAO.countOverdue();
    }

    public int getNombreReservationsActives() {
        return reservationDAO.countActive();
    }

    public double getPenalitesTotales() {
        return adherentDAO.getTotalUnpaidPenalties();
    }

    public double getTauxOccupation() {
        int total = livreDAO.countExemplairesTotal();
        int disponibles = livreDAO.countExemplairesDisponibles();
        if (total == 0) return 0;
        return ((double) (total - disponibles) / total) * 100;
    }

    // Statistiques temporelles
    public Map<String, Integer> getEmpruntsParMois(int annee) {
        Map<String, Integer> resultats = new HashMap<>();
        // Implémenter la requête par mois
        return resultats;
    }

    public Map<String, Integer> getFrequentationJournaliere(LocalDate date) {
        Map<String, Integer> resultats = new HashMap<>();
        // Implémenter la requête journalière
        return resultats;
    }

    // Top listes
    public List<Object[]> getTopLivres(int limite) {
        return empruntDAO.getMostBorrowedBooks(limite);
    }

    public List<Object[]> getTopCategories(int limite) {
        // Implémenter la requête
        return List.of();
    }

    public List<Object[]> getTopAdherents(int limite) {
        // Implémenter la requête
        return List.of();
    }

    // Analyses
    public double getTauxRenouvellement() {
        int totalEmprunts = empruntDAO.countTotal();
        int renouvelles = 0; // À implémenter dans DAO
        if (totalEmprunts == 0) return 0;
        return ((double) renouvelles / totalEmprunts) * 100;
    }

    public double getTauxRetard() {
        int totalEmprunts = empruntDAO.countTotal();
        int retards = empruntDAO.countOverdue();
        if (totalEmprunts == 0) return 0;
        return ((double) retards / totalEmprunts) * 100;
    }

    public String getTendance() {
        // Analyser la tendance des derniers mois
        // Simuler pour l'instant
        return "↗ En hausse de 12% ce mois";
    }

    // Rapports détaillés
    public Map<String, Object> getRapportComplet(LocalDate debut, LocalDate fin) {
        Map<String, Object> rapport = new HashMap<>();

        rapport.put("periode", debut + " - " + fin);
        rapport.put("dateGeneration", LocalDate.now());

        // Ajouter les statistiques
        rapport.put("livres", getNombreTotalLivres());
        rapport.put("adherents", getNombreTotalAdherents());
        rapport.put("emprunts", getNombreEmpruntsActifs());
        rapport.put("retards", getNombreRetards());
        rapport.put("penalites", getPenalitesTotales());

        return rapport;
    }
}