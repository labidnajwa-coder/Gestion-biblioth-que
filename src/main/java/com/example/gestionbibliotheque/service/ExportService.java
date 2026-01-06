package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.*;
import com.example.gestionbibliotheque.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExportService {

    private static final Logger logger = Logger.getLogger(ExportService.class.getName());

    private final AdherentDAO adherentDAO;
    private final LivreDAO livreDAO;
    private final EmpruntDAO empruntDAO;
    private final ReservationDAO reservationDAO;

    private final Gson gson;

    public ExportService() {
        this.adherentDAO = new AdherentDAO();
        this.livreDAO = new LivreDAO();
        this.empruntDAO = new EmpruntDAO();
        this.reservationDAO = new ReservationDAO();

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .create();
    }

    public boolean exportAdherentsToJson(String filePath) {
        try {
            List<Adherent> adherents = adherentDAO.findAllActive();
            JsonArray jsonArray = new JsonArray();

            for (Adherent adherent : adherents) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("numero", adherent.getNumeroAdherent());
                jsonObject.addProperty("nom", adherent.getNom());
                jsonObject.addProperty("prenom", adherent.getPrenom());
                jsonObject.addProperty("email", adherent.getEmail());
                jsonObject.addProperty("telephone", adherent.getTelephone());
                jsonObject.addProperty("adresse", adherent.getAdresse());
                jsonObject.addProperty("dateInscription", adherent.getDateInscription().toString());
                jsonObject.addProperty("dateExpiration", adherent.getDateExpiration().toString());
                jsonObject.addProperty("penalites", adherent.getPenalitesImpayees());

                jsonArray.add(jsonObject);
            }

            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(jsonArray, writer);
                logger.info("Export JSON des adhérents réussi: " + filePath);
                return true;
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'export JSON des adhérents", e);
            return false;
        }
    }

    public boolean exportLivresToJson(String filePath) {
        try {
            List<Livre> livres = livreDAO.findAll();
            JsonArray jsonArray = new JsonArray();

            for (Livre livre : livres) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("isbn", livre.getIsbn());
                jsonObject.addProperty("titre", livre.getTitre());
                jsonObject.addProperty("auteur", livre.getAuteur());
                jsonObject.addProperty("editeur", livre.getEditeur());
                jsonObject.addProperty("annee", livre.getAnneePublication());
                jsonObject.addProperty("categorie", livre.getCategorie());
                jsonObject.addProperty("exemplaires", livre.getNombreExemplaires());
                jsonObject.addProperty("disponibles", livre.getExemplairesDisponibles());

                jsonArray.add(jsonObject);
            }

            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(jsonArray, writer);
                logger.info("Export JSON des livres réussi: " + filePath);
                return true;
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'export JSON des livres", e);
            return false;
        }
    }

    public boolean exportEmpruntsToCsv(String filePath, LocalDate dateDebut, LocalDate dateFin) {
        try {
            List<Emprunt> emprunts = empruntDAO.searchByPeriod(dateDebut, dateFin);

            try (FileWriter writer = new FileWriter(filePath)) {
                // En-tête CSV
                writer.write("ID;Adhérent;Livre;Date Emprunt;Date Retour Prévue;Date Retour Effectif;Statut;Pénalité\n");

                // Données
                for (Emprunt emprunt : emprunts) {
                    String ligne = String.format("%d;%s;%s;%s;%s;%s;%s;%.2f\n",
                            emprunt.getId(),
                            emprunt.getAdherent().getNomComplet(),
                            emprunt.getExemplaire().getLivre().getTitre(),
                            emprunt.getDateEmprunt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            emprunt.getDateRetourPrevu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            emprunt.getDateRetourEffectif() != null ?
                                    emprunt.getDateRetourEffectif().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "En cours",
                            emprunt.estEnRetard() ? "Retard" : (emprunt.estEnCours() ? "En cours" : "Terminé"),
                            emprunt.getPenalite()
                    );
                    writer.write(ligne);
                }

                logger.info("Export CSV des emprunts réussi: " + filePath);
                return true;
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'export CSV des emprunts", e);
            return false;
        }
    }

    public boolean exportStatistiquesToJson(String filePath) {
        try {
            JsonObject statistiques = new JsonObject();

            // Statistiques générales
            statistiques.addProperty("totalLivres", livreDAO.countTotal());
            statistiques.addProperty("totalExemplaires", livreDAO.countExemplairesTotal());
            statistiques.addProperty("exemplairesDisponibles", livreDAO.countExemplairesDisponibles());
            statistiques.addProperty("totalAdherents", adherentDAO.countTotal());
            statistiques.addProperty("adherentsActifs", adherentDAO.findAllActive().size());
            statistiques.addProperty("totalEmprunts", empruntDAO.countTotal());
            statistiques.addProperty("empruntsActifs", empruntDAO.countActive());
            statistiques.addProperty("empruntsEnRetard", empruntDAO.countOverdue());
            statistiques.addProperty("totalReservations", reservationDAO.countTotal());
            statistiques.addProperty("reservationsActives", reservationDAO.countActive());

            // Livres les plus empruntés
            JsonArray livresPopulaires = new JsonArray();
            List<Object[]> topLivres = empruntDAO.getMostBorrowedBooks(10);
            for (Object[] livre : topLivres) {
                JsonObject livreObj = new JsonObject();
                livreObj.addProperty("titre", (String) livre[0]);
                livreObj.addProperty("auteur", (String) livre[1]);
                livreObj.addProperty("nbEmprunts", (Integer) livre[2]);
                livresPopulaires.add(livreObj);
            }
            statistiques.add("livresPopulaires", livresPopulaires);

            // Catégories
            JsonArray categories = new JsonArray();
            for (String categorie : livreDAO.getCategories()) {
                categories.add(categorie);
            }
            statistiques.add("categories", categories);

            // Date de génération
            statistiques.addProperty("dateGeneration", LocalDate.now().toString());

            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(statistiques, writer);
                logger.info("Export JSON des statistiques réussi: " + filePath);
                return true;
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'export JSON des statistiques", e);
            return false;
        }
    }

    public String generateReportContent(String type, LocalDate dateDebut, LocalDate dateFin) {
        StringBuilder report = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        report.append("RAPPORT - GESTION BIBLIOTHÈQUE\n");
        report.append("================================\n");
        report.append("Type: ").append(type).append("\n");
        report.append("Période: ").append(dateDebut.format(formatter))
                .append(" - ").append(dateFin.format(formatter)).append("\n");
        report.append("Date de génération: ").append(LocalDate.now().format(formatter)).append("\n\n");

        switch (type) {
            case "EMPRUNTS":
                List<Emprunt> emprunts = empruntDAO.searchByPeriod(dateDebut, dateFin);
                report.append("Nombre total d'emprunts: ").append(emprunts.size()).append("\n\n");

                for (Emprunt emprunt : emprunts) {
                    report.append(String.format("- %s a emprunté '%s' le %s (Retour: %s)\n",
                            emprunt.getAdherent().getNomComplet(),
                            emprunt.getExemplaire().getLivre().getTitre(),
                            emprunt.getDateEmprunt().format(formatter),
                            emprunt.getDateRetourEffectif() != null ?
                                    emprunt.getDateRetourEffectif().format(formatter) : "En cours"
                    ));
                }
                break;

            case "ADHERENTS":
                List<Adherent> adherents = adherentDAO.findAllActive();
                report.append("Nombre total d'adhérents: ").append(adherents.size()).append("\n\n");

                for (Adherent adherent : adherents) {
                    report.append(String.format("- %s (%s) - Tél: %s - Expire: %s\n",
                            adherent.getNomComplet(),
                            adherent.getNumeroAdherent(),
                            adherent.getTelephone(),
                            adherent.getDateExpiration().format(formatter)
                    ));
                }
                break;

            case "RETARDS":
                List<Emprunt> retards = empruntDAO.findOverdue();
                report.append("Nombre total de retards: ").append(retards.size()).append("\n\n");

                for (Emprunt retard : retards) {
                    int joursRetard = retard.calculerJoursRetard();
                    report.append(String.format("- %s - '%s' - Retard de %d jours - Pénalité: %.2f€\n",
                            retard.getAdherent().getNomComplet(),
                            retard.getExemplaire().getLivre().getTitre(),
                            joursRetard,
                            retard.calculerPenalite(0.50)
                    ));
                }
                break;
        }

        return report.toString();
    }
}