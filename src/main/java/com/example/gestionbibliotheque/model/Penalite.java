package com.example.gestionbibliotheque.model;

import java.time.LocalDate;

public class Penalite {
    private int id;
    private Emprunt emprunt;
    private double montant;
    private LocalDate dateCreation;
    private LocalDate datePaiement;
    private boolean payee = false;
    private String motif;

    // Constructeur
    public Penalite(Emprunt emprunt, double montant, String motif) {
        this.emprunt = emprunt;
        this.montant = montant;
        this.motif = motif;
        this.dateCreation = LocalDate.now();
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Emprunt getEmprunt() { return emprunt; }
    public void setEmprunt(Emprunt emprunt) { this.emprunt = emprunt; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate date) { this.dateCreation = date; }

    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate date) { this.datePaiement = date; }

    public boolean isPayee() { return payee; }
    public void setPayee(boolean payee) { this.payee = payee; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    // Méthodes métier
    public void enregistrerPaiement() {
        this.payee = true;
        this.datePaiement = LocalDate.now();
    }

    public double calculerInterets(double tauxJournalier, LocalDate dateCalcul) {
        if (payee) return 0;

        long jours = dateCreation.until(dateCalcul, java.time.temporal.ChronoUnit.DAYS);
        if (jours > 30) { // Intérêts après 30 jours
            return montant * tauxJournalier * (jours - 30);
        }
        return 0;
    }
}
