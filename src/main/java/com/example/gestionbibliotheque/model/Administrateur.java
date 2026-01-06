package com.example.gestionbibliotheque.model;


public class Administrateur extends Utilisateur {

    public Administrateur(String nom, String prenom, String email) {
        super(nom, prenom, email, "ADMINISTRATEUR");
    }

    @Override
    public boolean peutAcceder(String permission) {
        // L'admin a accès à tout
        return true;
    }
}