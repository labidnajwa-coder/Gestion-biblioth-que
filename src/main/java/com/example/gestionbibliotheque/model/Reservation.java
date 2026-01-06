package com.example.gestionbibliotheque.model;


import java.time.LocalDate;

public class Reservation {
    private int id;
    private Adherent adherent;
    private Livre livre;
    private LocalDate dateReservation;
    private LocalDate dateExpiration;
    private int position;
    private String statut; // EN_ATTENTE, NOTIFIEE, ANNULEE

    // Constructeur
    public Reservation(Adherent adherent, Livre livre, int position) {
        this.adherent = adherent;
        this.livre = livre;
        this.position = position;
        this.dateReservation = LocalDate.now();
        this.dateExpiration = dateReservation.plusDays(7); // Valable 7 jours
        this.statut = "EN_ATTENTE";
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    public LocalDate getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDate date) { this.dateReservation = date; }

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate date) { this.dateExpiration = date; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    // Méthodes métier
    public boolean estValide() {
        return statut.equals("EN_ATTENTE") &&
                LocalDate.now().isBefore(dateExpiration);
    }

    public boolean estExpiree() {
        return LocalDate.now().isAfter(dateExpiration);
    }

    public void notifier() {
        this.statut = "NOTIFIEE";
    }

    public void annuler() {
        this.statut = "ANNULEE";
    }
}
