package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.AdherentDAO;
import com.example.gestionbibliotheque.model.Adherent;

import java.time.LocalDate;
import java.util.List;

public class AdherentService {
    private AdherentDAO adherentDAO;

    public AdherentService() {
        this.adherentDAO = new AdherentDAO();
    }

    // CORRIGER CETTE MÉTHODE
    public List<Adherent> getAllAdherents() {
        return adherentDAO.findAll(); // Changer de findAllActive() à findAll()
    }

    // AJOUTER CETTE MÉTHODE
    public List<Adherent> getAllAdherentsActive() {
        return adherentDAO.findAllActive();
    }

    public Adherent getAdherentById(int id) {
        return adherentDAO.findById(id);
    }

    public Adherent getAdherentByNumero(String numero) {
        return adherentDAO.findByNumero(numero);
    }

    public boolean ajouterAdherent(Adherent adherent) {
        // Générer les dates par défaut si non définies
        if (adherent.getDateInscription() == null) {
            adherent.setDateInscription(LocalDate.now());
        }
        if (adherent.getDateExpiration() == null) {
            adherent.setDateExpiration(adherent.getDateInscription().plusYears(1));
        }

        return adherentDAO.save(adherent);
    }

    public Adherent getAdherentByEmail(String email) {
        // Vous pouvez ajouter cette méthode dans AdherentDAO
        // Ou utiliser une recherche
        List<Adherent> adherents = adherentDAO.search("Email", email);
        return adherents.isEmpty() ? null : adherents.get(0);
    }

    // Gérer adhérents
    public boolean creerAdherent(Adherent adherent) {
        // Générer un numéro d'adhérent si non fourni
        if (adherent.getNumeroAdherent() == null || adherent.getNumeroAdherent().isEmpty()) {
            adherent.setNumeroAdherent(generateNumeroAdherent());
        }

        // Définir les dates par défaut
        if (adherent.getDateInscription() == null) {
            adherent.setDateInscription(java.time.LocalDate.now());
        }
        if (adherent.getDateExpiration() == null) {
            adherent.setDateExpiration(adherent.getDateInscription().plusYears(1));
        }

        // L'adhérent doit être enregistré via AuthService d'abord
        return false; // À implémenter avec AuthService
    }

    public boolean modifierAdherent(Adherent adherent) {
        return adherentDAO.update(adherent);
    }

    public boolean supprimerAdherent(int id) {
        // Vérifier s'il n'y a pas d'emprunts en cours avant suppression
        if (adherentDAO.hasActiveLoans(id)) {
            return false;
        }
        return adherentDAO.delete(id);
    }

    public boolean desactiverAdherent(int id) {
        return adherentDAO.deactivate(id);
    }

    // Dans AdherentService.java, ajouter cette méthode si elle n'existe pas
    public List<Adherent> listerAdherents() {
        return adherentDAO.findAll();
    }

    public Adherent consulterAdherent(int id) {
        return adherentDAO.findById(id);
    }

    public List<Adherent> rechercherAdherents(String critere, String valeur) {
        return adherentDAO.search(critere, valeur);
    }

    public boolean verifierAdherentActif(int adherentId) {
        Adherent adherent = adherentDAO.findById(adherentId);
        if (adherent != null) {
            // Vérifier si l'adhérent n'est pas pénalisé et que son adhésion n'a pas expiré
            boolean adhésionValide = adherent.getPenalitesImpayees() <= 0 &&
                    !adherent.getDateExpiration().isBefore(java.time.LocalDate.now());
            return adhésionValide && adherent.isActif();
        }
        return false;
    }

    public boolean verifierQuotaEmprunts(int adherentId) {
        // Vérifier le nombre d'emprunts en cours
        int nbEmpruntsEnCours = adherentDAO.countActiveLoans(adherentId);

        // Maximum 5 emprunts en cours pour un adhérent
        return nbEmpruntsEnCours < 5;
    }

    public boolean incrementerEmpruntsEnCours(int adherentId) {
        // Cette logique doit être gérée lors de la création d'un emprunt
        return true;
    }

    public boolean decrementerEmpruntsEnCours(int adherentId) {
        // Cette logique doit être gérée lors du retour d'un emprunt
        return true;
    }

    public boolean appliquerPenalite(int adherentId, double montant) {
        Adherent adherent = adherentDAO.findById(adherentId);
        if (adherent != null) {
            double nouvellesPenalites = adherent.getPenalitesImpayees() + montant;
            return adherentDAO.updatePenalties(adherentId, nouvellesPenalites);
        }
        return false;
    }

    public boolean retirerPenalite(int adherentId) {
        return adherentDAO.updatePenalties(adherentId, 0);
    }

    public List<Adherent> getAdherentsPenalises() {
        return adherentDAO.findWithUnpaidPenalties();
    }

    public List<Adherent> getAdherentsAvecRetards() {
        return adherentDAO.findWithOverdueLoans();
    }

    public List<Adherent> getAdherentsExpirantBientot(int jours) {
        return adherentDAO.findExpiringSoon(jours);
    }

    public boolean renouvelerAdhesion(int adherentId) {
        return adherentDAO.renewMembership(adherentId);
    }

    public int getNombreEmpruntsEnCours(int adherentId) {
        return adherentDAO.countActiveLoans(adherentId);
    }

    public boolean aDesEmpruntsActifs(int adherentId) {
        return adherentDAO.hasActiveLoans(adherentId);
    }

    // Méthodes utilitaires
    private String generateNumeroAdherent() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return "ADH" + timestamp.substring(timestamp.length() - 6);
    }
}