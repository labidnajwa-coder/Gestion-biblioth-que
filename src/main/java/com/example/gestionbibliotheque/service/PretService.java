package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.EmpruntDAO;
import com.example.gestionbibliotheque.dao.AdherentDAO;
import com.example.gestionbibliotheque.dao.LivreDAO;
import com.example.gestionbibliotheque.model.Emprunt;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Exemplaire;
import java.time.LocalDate;
import java.util.List;

public class PretService {
    private EmpruntDAO empruntDAO;
    private AdherentDAO adherentDAO;
    private LivreDAO livreDAO;
    private AdherentService adherentService;

    public PretService() {
        this.empruntDAO = new EmpruntDAO();
        this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
        this.adherentService = new AdherentService();
    }

    // Enregistrer prêt
    public Emprunt creerEmprunt(String numeroAdherent, String codeExemplaire) {
        // Récupérer adhérent
        Adherent adherent = adherentDAO.findByNumero(numeroAdherent);
        if (adherent == null) {
            throw new IllegalArgumentException("Adhérent non trouvé");
        }

        // Vérifier éligibilité adhérent
        if (!verifierEligibiliteAdherent(adherent)) {
            throw new IllegalStateException("Adhérent non éligible. Raisons possibles:\n" +
                    "• Adhésion expirée\n" +
                    "• Quota d'emprunts atteint\n" +
                    "• Pénalités impayées: " + adherent.getPenalitesImpayees() + " €");
        }

        // Récupérer exemplaire
        Exemplaire exemplaire = livreDAO.findExemplaireByCode(codeExemplaire);
        if (exemplaire == null) {
            throw new IllegalArgumentException("Exemplaire non trouvé");
        }

        if (!exemplaire.isDisponible()) {
            throw new IllegalStateException("Exemplaire non disponible. Statut: " + exemplaire.getEtat());
        }

        // Vérifier si déjà emprunté par le même adhérent
        boolean dejaEmprunte = empruntDAO.isAlreadyBorrowed(adherent.getId(),
                exemplaire.getLivre().getId());

        if (dejaEmprunte) {
            throw new IllegalStateException("L'adhérent a déjà emprunté ce livre");
        }

        // Créer emprunt
        Emprunt emprunt = new Emprunt(adherent, exemplaire);
        emprunt.setAdherent(adherent);
        emprunt.setExemplaire(exemplaire);
        emprunt.setDateEmprunt(LocalDate.now());
        emprunt.setDateRetourPrevu(LocalDate.now().plusDays(21)); // 3 semaines
        emprunt.setStatut("EN_COURS");

        // Sauvegarder
        int id = empruntDAO.save(emprunt);
        if (id > 0) {
            emprunt.setId(id);

            // Mettre à jour l'exemplaire
            exemplaire.setDisponible(false);
            livreDAO.updateExemplaire(exemplaire);

            adherent.ajouterEmprunt(emprunt);
            return emprunt;
        }

        return null;
    }

    // Enregistrer retour
    public Emprunt enregistrerRetour(String codeBarres) {
        // Trouver emprunt actif
        Emprunt emprunt = empruntDAO.findActiveByExemplaireCode(codeBarres);
        if (emprunt == null) {
            throw new IllegalArgumentException("Aucun emprunt actif trouvé pour cet exemplaire");
        }

        // Vérifier si déjà retourné
        if (emprunt.getDateRetourEffectif() != null) {
            throw new IllegalStateException("Ce livre a déjà été retourné le " +
                    emprunt.getDateRetourEffectif());
        }

        // Enregistrer retour
        emprunt.setDateRetourEffectif(LocalDate.now());
        emprunt.setStatut("RETOURNE");

        // Calculer pénalité si retard
        if (estEnRetard(emprunt)) {
            int joursRetard = calculerJoursRetard(emprunt);
            double penalite = joursRetard * 0.50; // 0.50€ par jour
            emprunt.setPenalite(penalite);

            // Mettre à jour pénalités adhérent
            Adherent adherent = emprunt.getAdherent();
            adherentService.appliquerPenalite(adherent.getId(), penalite);

            // Enregistrer pénalité
            empruntDAO.savePenalite(emprunt.getId(), penalite, "Retard de " + joursRetard + " jours");
        }

        // Mettre à jour emprunt
        empruntDAO.update(emprunt);

        // Mettre à jour exemplaire
        Exemplaire exemplaire = emprunt.getExemplaire();
        exemplaire.setDisponible(true);
        livreDAO.updateExemplaire(exemplaire);

        return emprunt;
    }

    // Renouveler prêt
    public boolean renouvelerEmprunt(String codeBarres) {
        Emprunt emprunt = empruntDAO.findActiveByExemplaireCode(codeBarres);
        if (emprunt == null) {
            throw new IllegalArgumentException("Aucun emprunt actif trouvé");
        }

        if (!peutEtreProlonge(emprunt)) {
            throw new IllegalStateException("Emprunt non prolongeable. Raisons possibles:\n" +
                    "• Déjà prolongé\n" +
                    "• En retard\n" +
                    "• Livre réservé");
        }

        // Vérifier réservations
        boolean hasReservations = empruntDAO.hasReservationsForBook(
                getLivreIdFromExemplaire(emprunt.getExemplaire()));

        if (hasReservations) {
            throw new IllegalStateException("Impossible de prolonger: le livre est réservé");
        }

        // Prolonger de 2 semaines
        emprunt.setDateRetourPrevu(emprunt.getDateRetourPrevu().plusWeeks(2));
        emprunt.setProlonge(true);

        // Mettre à jour
        return empruntDAO.update(emprunt);
    }

    // Gérer retards
    public List<Emprunt> getPretsEnRetard() {
        return empruntDAO.findOverdue();
    }

    public List<Emprunt> getPretsEnCours() {
        return empruntDAO.findAllActive();
    }

    public List<Emprunt> getHistoriqueAdherent(String numeroAdherent) {
        Adherent adherent = adherentDAO.findByNumero(numeroAdherent);
        if (adherent != null) {
            return empruntDAO.findByAdherent(adherent.getId());
        }
        return java.util.Collections.emptyList();
    }

    public Exemplaire rechercherExemplaire(String code) {
        return livreDAO.findExemplaireByCode(code);
    }

    public Adherent rechercherAdherent(String numero) {
        return adherentDAO.findByNumero(numero);
    }

    public List<Emprunt> rechercherEmpruntsParPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return empruntDAO.searchByPeriod(dateDebut, dateFin);
    }

    // Méthodes d'aide
    private boolean verifierEligibiliteAdherent(Adherent adherent) {
        return adherentService.verifierAdherentActif(adherent.getId()) &&
                adherentService.verifierQuotaEmprunts(adherent.getId());
    }

    private boolean estEnRetard(Emprunt emprunt) {
        return emprunt.getDateRetourPrevu().isBefore(LocalDate.now()) &&
                emprunt.getDateRetourEffectif() == null;
    }

    private int calculerJoursRetard(Emprunt emprunt) {
        if (!estEnRetard(emprunt)) return 0;
        return (int) java.time.temporal.ChronoUnit.DAYS.between(
                emprunt.getDateRetourPrevu(),
                LocalDate.now()
        );
    }

    private boolean peutEtreProlonge(Emprunt emprunt) {
        return !emprunt.isProlonge() &&
                !estEnRetard(emprunt) &&
                emprunt.getDateRetourPrevu().isAfter(LocalDate.now().minusDays(7));
    }

    private int getLivreIdFromExemplaire(Exemplaire exemplaire) {
        // Cette méthode nécessite que Exemplaire ait une référence à Livre
        // À adapter selon votre modèle
        return -1;
    }

    // Statistiques
    public int getNombrePretsEnCours() {
        return empruntDAO.countActive();
    }

    public int getNombrePretsEnRetard() {
        return empruntDAO.countOverdue();
    }

    public int getNombrePretsMois() {
        return empruntDAO.countThisMonth();
    }

    public double getTotalPenalites() {
        return empruntDAO.getTotalPenalties();
    }

    public List<Object[]> getLivresPlusEmpruntes(int limit) {
        return empruntDAO.getMostBorrowedBooks(limit);
    }
}