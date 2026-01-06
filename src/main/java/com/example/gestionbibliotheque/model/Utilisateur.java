package com.example.gestionbibliotheque.model;


import java.time.LocalDate;

public abstract class Utilisateur {
    protected int id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String motDePasse;
    protected String role;
    protected LocalDate dateCreation;
    protected boolean actif;

    // Constructeur
    public Utilisateur(String nom, String prenom, String email, String role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.dateCreation = LocalDate.now();
        this.actif = true;
        this.motDePasse = genererMotDePasseParDefaut();
    }

    // Constructeur avec ID (pour chargement depuis la base)
    public Utilisateur(int id, String nom, String prenom, String email, String role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.actif = true;
        this.dateCreation = LocalDate.now();
        this.motDePasse = genererMotDePasseParDefaut();
    }

    private String genererMotDePasseParDefaut() {
        // Générer un mot de passe par défaut
        return "pass" + this.email.hashCode() % 10000;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    // Méthodes communes
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public abstract boolean peutAcceder(String permission);
}
