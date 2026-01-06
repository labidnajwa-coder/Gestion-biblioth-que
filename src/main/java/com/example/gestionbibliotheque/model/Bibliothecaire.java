package com.example.gestionbibliotheque.model;

public class Bibliothecaire extends Utilisateur {
    private String matricule;
    private String niveauAutorisation;

    public Bibliothecaire(String nom, String prenom, String email, String matricule) {
        super(nom, prenom, email, "BIBLIOTHECAIRE");
        this.matricule = matricule;
        this.niveauAutorisation = "NIVEAU_1";
    }

    // Getters & Setters - AJOUTER LES SETTERS MANQUANTS
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; } // AJOUTER

    public String getNiveauAutorisation() { return niveauAutorisation; }
    public void setNiveauAutorisation(String niveau) { this.niveauAutorisation = niveau; }

    @Override
    public boolean peutAcceder(String permission) {
        switch (permission) {
            case "GERER_ADHERENTS":
            case "GERER_LIVRES":
            case "GERER_PRETS":
            case "GERER_RESERVATIONS":
            case "GERER_RETARDS":
            case "RENOUVELER_PRET":
                return true;
            default:
                return false;
        }
    }
}