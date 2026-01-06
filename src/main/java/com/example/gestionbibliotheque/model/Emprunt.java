package com.example.gestionbibliotheque.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprunt {
    private int id;
    private Adherent adherent;
    private Exemplaire exemplaire;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevu;
    private LocalDate dateRetourEffectif;
    private boolean prolonge = false;
    private double penalite = 0;
    private String statut; // AJOUTER CETTE LIGNE

    // Constructeur par défaut
    public Emprunt() {
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevu = dateEmprunt.plusWeeks(3);
        this.statut = "EN_COURS"; // Définir un statut par défaut
    }

    // Constructeur pour nouvel emprunt
    public Emprunt(Adherent adherent, Exemplaire exemplaire) {
        this.adherent = adherent;
        this.exemplaire = exemplaire;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevu = dateEmprunt.plusWeeks(3); // 3 semaines par défaut
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Exemplaire getExemplaire() { return exemplaire; }
    public void setExemplaire(Exemplaire exemplaire) { this.exemplaire = exemplaire; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate date) { this.dateEmprunt = date; }

    public LocalDate getDateRetourPrevu() { return dateRetourPrevu; }
    public void setDateRetourPrevu(LocalDate date) { this.dateRetourPrevu = date; }

    public LocalDate getDateRetourEffectif() { return dateRetourEffectif; }
    public void setDateRetourEffectif(LocalDate date) { this.dateRetourEffectif = date; }

    public boolean isProlonge() { return prolonge; }
    public void setProlonge(boolean prolonge) { this.prolonge = prolonge; }

    public double getPenalite() { return penalite; }
    public void setPenalite(double penalite) { this.penalite = penalite; }

    // AJOUTER LES GETTERS/SETTERS POUR STATUT
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    // Méthodes métier
    public boolean estEnCours() {
        return dateRetourEffectif == null;
    }

    public boolean estEnRetard() {
        if (!estEnCours()) return false;
        return LocalDate.now().isAfter(dateRetourPrevu);
    }

    public int calculerJoursRetard() {
        if (!estEnRetard()) return 0;
        return (int) ChronoUnit.DAYS.between(dateRetourPrevu, LocalDate.now());
    }

    public double calculerPenalite(double tauxJournalier) {
        if (!estEnRetard()) return 0;
        int joursRetard = calculerJoursRetard();
        return joursRetard * tauxJournalier;
    }

    public boolean peutEtreProlonge() {
        return estEnCours() && !prolonge && !estEnRetard();
    }

    public void prolonger(int jours) {
        if (peutEtreProlonge()) {
            dateRetourPrevu = dateRetourPrevu.plusDays(jours);
            prolonge = true;
        }
    }

    public void enregistrerRetour() {
        dateRetourEffectif = LocalDate.now();
        exemplaire.marquerDisponible();
        this.statut = "RETOURNE"; // Mettre à jour le statut
    }
}
