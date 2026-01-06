package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.Adherent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class FicheAdherentController {

    @FXML private Label lblNumero;
    @FXML private Label lblNomComplet;
    @FXML private Label lblEmail;
    @FXML private Label lblTelephone;
    @FXML private Label lblAdresse;
    @FXML private Label lblDateInscription;
    @FXML private Label lblDateExpiration;
    @FXML private Label lblPenalites;
    @FXML private Label lblStatut;

    private Adherent adherent;

    public void setAdherent(Adherent adherent) {
        this.adherent = adherent;
        afficherDetails();
    }

    private void afficherDetails() {
        if (adherent != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            lblNumero.setText(adherent.getNumeroAdherent());
            lblNomComplet.setText(adherent.getPrenom() + " " + adherent.getNom());
            lblEmail.setText(adherent.getEmail());
            lblTelephone.setText(adherent.getTelephone());
            lblAdresse.setText(adherent.getAdresse());
            lblDateInscription.setText(adherent.getDateInscription().format(formatter));
            lblDateExpiration.setText(adherent.getDateExpiration().format(formatter));
            lblPenalites.setText(String.format("%.2f €", adherent.getPenalitesImpayees()));

            // Déterminer statut
            if (!adherent.isActif()) {
                lblStatut.setText("INACTIF");
                lblStatut.setStyle("-fx-text-fill: gray; -fx-font-weight: bold;");
            } else if (adherent.getDateExpiration().isBefore(java.time.LocalDate.now())) {
                lblStatut.setText("ADHÉSION EXPIRÉE");
                lblStatut.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else if (adherent.getPenalitesImpayees() > 0) {
                lblStatut.setText("PÉNALITÉS IMPAYÉES");
                lblStatut.setStyle("-fx-text-fill: #ff6b6b; -fx-font-weight: bold;");
            } else if (adherent.aDesRetards()) {
                lblStatut.setText("RETARDS");
                lblStatut.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
            } else {
                lblStatut.setText("ACTIF");
                lblStatut.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            }
        }
    }

    @FXML
    private void handleFermer() {
        Stage stage = (Stage) lblNumero.getScene().getWindow();
        stage.close();
    }
}