package com.example.gestionbibliotheque.controller;


import com.example.gestionbibliotheque.model.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import com.example.gestionbibliotheque.controller.StatistiquesController;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.time.LocalTime;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardController {

    @FXML private Label lblWelcome;
    @FXML private Label lblRole;
    @FXML private Label lblDateHeure;
    @FXML private Button btnAdherents;
    @FXML private Button btnLivres;
    @FXML private Button btnPrets;
    @FXML private Button btnReservations;
    @FXML private Button btnRetards;
    @FXML private Button btnAdmin;
    @FXML private Button btnLogout;
    @FXML private Button btnStatistiques;
    @FXML private AnchorPane contentPane;

    private Utilisateur utilisateurConnecte;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        updateUI();
        startClock();
    }

    private void updateUI() {
        if (utilisateurConnecte != null) {
            lblWelcome.setText("Bienvenue, " + utilisateurConnecte.getPrenom() + " " + utilisateurConnecte.getNom());
            lblRole.setText("Rôle: " + utilisateurConnecte.getRole());

            // Masquer boutons selon le rôle
            switch (utilisateurConnecte.getRole()) {
                case "ADHERENT":
                    btnAdherents.setVisible(false);
                    btnLivres.setVisible(false);
                    btnAdmin.setVisible(false);
                    btnRetards.setVisible(false);
                    break;
                case "BIBLIOTHECAIRE":
                    btnAdmin.setVisible(false);
                    break;
                case "ADMINISTRATEUR":
                    // Tout visible
                    break;
            }
        }
    }

    @FXML
    private void initialize() {
        setupButtonHandlers();
    }

    private void setupButtonHandlers() {
        btnAdherents.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/adherents.fxml"));
        btnLivres.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/livres.fxml"));
        btnPrets.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/prets.fxml"));
        btnReservations.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/reservations.fxml"));
        btnRetards.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/retards.fxml"));
        btnAdmin.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/admin.fxml"));
        btnStatistiques.setOnAction(e -> loadView("/com/example/gestionbibliotheque/views/statistiques.fxml"));

        btnLogout.setOnAction(e -> handleLogout());
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            // AJOUTEZ CE BLOOC POUR StatistiquesController :
            if (fxmlPath.contains("statistiques.fxml")) {
                Object controller = loader.getController();
                if (controller instanceof StatistiquesController) {
                    ((StatistiquesController) controller).setUtilisateurConnecte(utilisateurConnecte);
                }
            }
            // FIN DE L'AJOUT

            // Injecter l'utilisateur connecté aux contrôleurs
            Object controller = loader.getController();
            if (controller instanceof AdherentController) {
                ((AdherentController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof AdminController) {
                ((AdminController) controller).setUtilisateurConnecte(utilisateurConnecte);
            }

            contentPane.getChildren().setAll(view);
            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la vue: " + e.getMessage());
        }
    }

    private void showStatistiques() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionbibliotheque/views/statistiques.fxml"));
            Parent root = loader.load();

            StatistiquesController controller = loader.getController();
            controller.setUtilisateurConnecte(utilisateurConnecte);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Statistiques de la Bibliothèque");
            stage.show();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir les statistiques");
        }
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Êtes-vous sûr de vouloir vous déconnecter ?");
        alert.setContentText("Toutes les modifications non sauvegardées seront perdues.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionbibliotheque/views/login.fxml"));
                    Parent root = loader.load();

                    Stage stage = (Stage) btnLogout.getScene().getWindow();
                    stage.setScene(new Scene(root, 800, 600));
                    stage.setTitle("Connexion - Gestion Bibliothèque");

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void startClock() {
        Thread clockThread = new Thread(() -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            while (true) {
                try {
                    LocalDateTime now = LocalDateTime.now();
                    javafx.application.Platform.runLater(() -> {
                        lblDateHeure.setText(now.format(formatter));
                    });
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}

