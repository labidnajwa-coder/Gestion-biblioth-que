package com.example.gestionbibliotheque.model;

import java.util.ArrayList;
import java.util.List;

public class Livre {
    private int id;
    private String isbn;
    private String titre;
    private String auteur;
    private String editeur;
    private int anneePublication;
    private String categorie;
    private String classification;
    private String resume;
    private List<Exemplaire> exemplaires = new ArrayList<>();

    // Constructeurs
    public Livre() {}

    public Livre(String isbn, String titre, String auteur, String editeur,
                 int annee, String categorie) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.editeur = editeur;
        this.anneePublication = annee;
        this.categorie = categorie;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public String getEditeur() { return editeur; }
    public void setEditeur(String editeur) { this.editeur = editeur; }

    public int getAnneePublication() { return anneePublication; }
    public void setAnneePublication(int annee) { this.anneePublication = annee; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }

    public String getResume() { return resume; }
    public void setResume(String resume) { this.resume = resume; }

    public List<Exemplaire> getExemplaires() { return exemplaires; }
    public void setExemplaires(List<Exemplaire> exemplaires) { this.exemplaires = exemplaires; }

    // Méthodes métier - CORRIGER LES RÉFÉRENCES
    public void ajouterExemplaire(Exemplaire exemplaire) {
        exemplaires.add(exemplaire);
        exemplaire.setLivre(this); // Associer le livre à l'exemplaire
    }

    public int getNombreExemplaires() {
        return exemplaires.size();
    }

    public int getExemplairesDisponibles() {
        return (int) exemplaires.stream()
                .filter(Exemplaire::isDisponible) // Changer de estDisponible() à isDisponible()
                .count();
    }

    public boolean estDisponible() {
        return getExemplairesDisponibles() > 0;
    }

    public Exemplaire getPremierExemplaireDisponible() {
        return exemplaires.stream()
                .filter(Exemplaire::isDisponible) // Changer de estDisponible() à isDisponible()
                .findFirst()
                .orElse(null);
    }
}
