package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.UtilisateurDAO;
import com.example.gestionbibliotheque.dao.AdherentDAO;
import com.example.gestionbibliotheque.dao.LivreDAO;
import com.example.gestionbibliotheque.model.*;
import java.util.List;

public class AdminService {

    private UtilisateurDAO utilisateurDAO;
    private AdherentDAO adherentDAO;
    private LivreDAO livreDAO;
    private AdherentService adherentService;
    private LivreService livreService;

    public AdminService() {
        this.utilisateurDAO = new UtilisateurDAO();
        this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
        this.adherentService = new AdherentService();
        this.livreService = new LivreService();
    }

    // Gérer rôles et permissions
    public boolean attribuerRoleBibliothecaire(int utilisateurId) {
        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId);
        if (utilisateur != null) {
            // Créer un nouveau bibliothécaire avec les mêmes informations
            Bibliothecaire bibliothecaire = new Bibliothecaire(
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getEmail(),
                    utilisateur.getMotDePasse()
            );
            bibliothecaire.setId(utilisateurId);
            bibliothecaire.setRole("BIBLIOTHECAIRE");
            bibliothecaire.setMatricule(generateMatricule());
            bibliothecaire.setActif(true);
            bibliothecaire.setDateCreation(utilisateur.getDateCreation());

            return utilisateurDAO.update(bibliothecaire);
        }
        return false;
    }

    public boolean attribuerRoleAdministrateur(int utilisateurId) {
        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId);
        if (utilisateur != null) {
            // Créer un nouvel administrateur avec les mêmes informations
            Administrateur administrateur = new Administrateur(
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getEmail()
            );
            administrateur.setId(utilisateurId);
            administrateur.setRole("ADMINISTRATEUR");
            administrateur.setMotDePasse(utilisateur.getMotDePasse());
            administrateur.setActif(true);
            administrateur.setDateCreation(utilisateur.getDateCreation());

            return utilisateurDAO.update(administrateur);
        }
        return false;
    }

    public boolean retirerRole(int utilisateurId) {
        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId);
        if (utilisateur != null) {
            // Retourner au rôle d'adhérent (ou désactiver selon la logique)
            utilisateur.setRole("ADHERENT");
            return utilisateurDAO.update(utilisateur);
        }
        return false;
    }

    public List<Utilisateur> getUtilisateursParRole(String role) {
        return utilisateurDAO.findByRole(role);
    }

    // Gérer les permissions
    public boolean peutGererAdherents() {
        return AuthService.estAdministrateur() || AuthService.estBibliothecaire();
    }

    public boolean peutGererLivres() {
        return AuthService.estAdministrateur() || AuthService.estBibliothecaire();
    }

    public boolean peutGererPrets() {
        return AuthService.estAdministrateur() || AuthService.estBibliothecaire();
    }

    public boolean peutGererReservations() {
        return AuthService.estAdministrateur() || AuthService.estBibliothecaire();
    }

    public boolean peutExporterDonnees() {
        return AuthService.estAdministrateur() || AuthService.estBibliothecaire();
    }

    public boolean peutGererUtilisateurs() {
        return AuthService.estAdministrateur();
    }

    // Statistiques administratives
    public String genererRapportMensuel() {
        StringBuilder rapport = new StringBuilder();
        rapport.append("=== RAPPORT MENSUEL BIBLIOTHÈQUE ===\n\n");

        AdherentService adherentService = new AdherentService();
        LivreService livreService = new LivreService();
        PretService pretService = new PretService();
        ReservationService reservationService = new ReservationService();

        rapport.append("STATISTIQUES GÉNÉRALES:\n");
        rapport.append("- Nombre d'adhérents: ").append(adherentService.listerAdherents().size()).append("\n");
        rapport.append("- Nombre de livres: ").append(livreService.getNombreTotalLivres()).append("\n");
      // rapport.append("- Nombre d'exemplaires: ").append(livreService.getNombreTotalExemplaires()).append("\n");
        rapport.append("- Prêts en cours: ").append(pretService.getNombrePretsEnCours()).append("\n");
        rapport.append("- Prêts en retard: ").append(pretService.getNombrePretsEnRetard()).append("\n");
        rapport.append("- Réservations actives: ").append(reservationService.getNombreReservationsActives()).append("\n");

        rapport.append("\nACTIVITÉ DU MOIS:\n");
        rapport.append("- Nouveaux emprunts: ").append(pretService.getNombrePretsMois()).append("\n");
        rapport.append("- Nouveaux adhérents: ").append(adherentDAO.countNewThisMonth()).append("\n");
        rapport.append("- Pénalités générées: ").append(pretService.getTotalPenalites()).append(" €\n");

        rapport.append("\nALERTES:\n");
        List<Adherent> adherentsRetard = adherentService.getAdherentsAvecRetards();
        if (!adherentsRetard.isEmpty()) {
            rapport.append("- Adhérents avec retards: ").append(adherentsRetard.size()).append("\n");
            for (Adherent adherent : adherentsRetard) {
                rapport.append("  * ").append(adherent.getNom()).append(" ")
                        .append(adherent.getPrenom()).append("\n");
            }
        }

        List<Adherent> adherentsExpirant = adherentService.getAdherentsExpirantBientot(30);
        if (!adherentsExpirant.isEmpty()) {
            rapport.append("\n- Adhérents dont l'adhésion expire dans 30 jours: ")
                    .append(adherentsExpirant.size()).append("\n");
        }

        return rapport.toString();
    }

    // Méthodes utilitaires
    private String generateMatricule() {
        return "BIB" + System.currentTimeMillis() % 10000;
    }

    // Gestion des utilisateurs
    public boolean desactiverUtilisateur(int utilisateurId) {
        return utilisateurDAO.deactivate(utilisateurId);
    }

    public boolean reactiverUtilisateur(int utilisateurId) {
        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId);
        if (utilisateur != null) {
            utilisateur.setActif(true);
            return utilisateurDAO.update(utilisateur);
        }
        return false;
    }

    // Vérification des permissions
    public boolean verifierPermission(String action) {
        switch (action) {
            case "GERER_ADHERENTS":
            case "GERER_LIVRES":
            case "GERER_PRETS":
            case "GERER_RESERVATIONS":
            case "EXPORTER_DONNEES":
                return peutGererAdherents();
            case "GERER_UTILISATEURS":
                return peutGererUtilisateurs();
            default:
                return false;
        }
    }
    // Gestion des utilisateurs
    public List<Utilisateur> listerUtilisateurs() {
        return utilisateurDAO.findAll();
    }

    public List<Utilisateur> listerUtilisateursParRole(String role) {
        return utilisateurDAO.findByRole(role);
    }

    public boolean ajouterUtilisateur(Utilisateur utilisateur) {
        return utilisateurDAO.save(utilisateur) > 0;
    }

    public boolean modifierUtilisateur(Utilisateur utilisateur) {
        return utilisateurDAO.update(utilisateur);
    }

    public boolean supprimerUtilisateur(int id) {
        return utilisateurDAO.delete(id);
    }

    // Gestion des adhérents (via AdherentService)
    public List<Adherent> listerAdherents() {
        return adherentService.getAllAdherentsActive(); // CORRIGER
    }

    public List<Adherent> listerAdherentsActifs() {
        return adherentService.getAllAdherentsActive();
    }

    public List<Adherent> listerAdherentsAvecRetards() {
        return adherentService.getAdherentsAvecRetards();
    }

    public boolean renouvelerAdhesionAdherent(int adherentId) {
        return adherentService.renouvelerAdhesion(adherentId);
    }

    // Gestion des livres
    public int getNombreTotalLivres() {
        return livreService.getNombreTotalLivres(); // CORRIGER
    }

    public int getNombreExemplairesTotal() {
        return livreService.getNombreExemplairesTotal(); // CORRIGER
    }

    public int getNombreExemplairesDisponibles() {
        return livreService.getNombreExemplairesDisponibles(); // CORRIGER
    }

    // Statistiques
    public int getNombreAdherentsTotal() {
        return adherentDAO.countTotal(); // Cette méthode existe dans AdherentDAO
    }

    public int getNombreNouveauxAdherents() {
        return adherentDAO.countNewThisMonth();
    }

    public int getNombreAdherentsExpirant() {
        return adherentDAO.countExpiringThisMonth();
    }

    public double getTotalPenalitesImpayees() {
        return adherentDAO.getTotalUnpaidPenalties();
    }

    // Gestion des rôles et permissions
    public boolean changerRoleUtilisateur(int utilisateurId, String nouveauRole) {
        Utilisateur utilisateur = utilisateurDAO.findById(utilisateurId);
        if (utilisateur != null) {
            utilisateur.setRole(nouveauRole);
            return utilisateurDAO.update(utilisateur);
        }
        return false;
    }

    public boolean reinitialiserMotDePasse(int utilisateurId, String nouveauMotDePasse) {
        // Hasher le mot de passe d'abord
        String hash = hashPassword(nouveauMotDePasse);
        return utilisateurDAO.updatePassword(utilisateurId, hash);
    }

    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Recherche avancée
    public List<Utilisateur> rechercherUtilisateurs(String critere, String valeur) {
        return utilisateurDAO.search(critere, valeur);
    }

    public List<Adherent> rechercherAdherents(String critere, String valeur) {
        return adherentService.rechercherAdherents(critere, valeur);
    }

    // Configuration système
    public boolean sauvegarderConfiguration(String cle, String valeur) {
        // Implémenter la sauvegarde en base de données ou fichier
        return true;
    }

    public String chargerConfiguration(String cle) {
        // Implémenter le chargement
        return "";
    }
}