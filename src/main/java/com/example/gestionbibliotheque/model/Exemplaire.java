package com.example.gestionbibliotheque.model;


import java.time.LocalDate;

public class Exemplaire {
    private int id;
    private String codeBarres;
    private String etat; // NEUF, BON, MOYEN, MAUVAIS
    private String localisation;
    private LocalDate dateAcquisition;
    private double prixAchat;
    private boolean disponible = true;
    private Livre livre; // AJOUTER CETTE LIGNE

    // Constructeurs
    public Exemplaire() {}

    public Exemplaire(String codeBarres, String etat, String localisation, double prix) {
        this.codeBarres = codeBarres;
        this.etat = etat;
        this.localisation = localisation;
        this.prixAchat = prix;
        this.dateAcquisition = LocalDate.now();
        this.disponible = true;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodeBarres() { return codeBarres; }
    public void setCodeBarres(String code) { this.codeBarres = code; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }

    public LocalDate getDateAcquisition() { return dateAcquisition; }
    public void setDateAcquisition(LocalDate date) { this.dateAcquisition = date; }

    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prix) { this.prixAchat = prix; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    // AJOUTER LES GETTERS/SETTERS POUR LIVRE
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    // Méthodes métier
    public boolean estEmpruntable() {
        return disponible && !etat.equals("MAUVAIS");
    }

    public void marquerEmprunte() {
        this.disponible = false;
    }

    public void marquerDisponible() {
        this.disponible = true;
    }

    // AJOUTER CETTE MÉTHODE POUR CORRIGER L'ERREUR
    public boolean estDisponible() {
        return disponible;
    }
}
