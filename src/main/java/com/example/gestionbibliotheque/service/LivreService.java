package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.LivreDAO;
import com.example.gestionbibliotheque.model.Livre;
import com.example.gestionbibliotheque.model.Exemplaire;

import java.util.List;

public class LivreService {

    private LivreDAO livreDAO;

    public LivreService() {
        this.livreDAO = new LivreDAO();
    }

    // Méthodes pour les livres
    public List<Livre> getAllLivres() {
        return livreDAO.findAll();
    }

    public Livre getLivreById(int id) {
        return livreDAO.findById(id);
    }

    public Livre getLivreByISBN(String isbn) {
        return livreDAO.findByISBN(isbn);
    }

    public List<Livre> rechercherLivres(String critere, String valeur) {
        return livreDAO.search(critere, valeur);
    }

    public List<Livre> rechercherMultiCriteres(String titre, String auteur, String categorie, String isbn) {
        return livreDAO.searchMultiCriteria(titre, auteur, categorie, isbn);
    }

    public boolean ajouterLivre(Livre livre) {
        int id = livreDAO.save(livre);
        return id > 0;
    }

    public boolean modifierLivre(Livre livre) {
        return livreDAO.update(livre);
    }

    public boolean supprimerLivre(int id) {
        return livreDAO.delete(id);
    }

    // Méthodes pour les exemplaires
    public Exemplaire getExemplaireByCode(String codeBarres) {
        return livreDAO.findExemplaireByCode(codeBarres);
    }

    public boolean ajouterExemplaire(Exemplaire exemplaire, int livreId) {
        return livreDAO.addExemplaire(exemplaire, livreId);
    }

    public boolean modifierExemplaire(Exemplaire exemplaire) {
        return livreDAO.updateExemplaire(exemplaire);
    }

    public boolean supprimerExemplaire(int exemplaireId) {
        return livreDAO.removeExemplaire(exemplaireId);
    }

    // Statistiques
    public int getNombreTotalLivres() {
        return livreDAO.countTotal();
    }

    public int getNombreExemplairesTotal() {
        return livreDAO.countExemplairesTotal();
    }

    public int getNombreExemplairesDisponibles() {
        return livreDAO.countExemplairesDisponibles();
    }

    public List<String> getCategories() {
        return livreDAO.getCategories();
    }

    public List<String> getEditeurs() {
        return livreDAO.getEditeurs();
    }
}