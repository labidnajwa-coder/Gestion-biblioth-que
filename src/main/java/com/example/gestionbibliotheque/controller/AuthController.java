package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;

public class AuthController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblError;
    @FXML private Hyperlink linkResetPassword;

    private AuthService authService;

    @FXML
    public void initialize() {
        authService = new AuthService();
        lblError.setVisible(false);

        // Enter pour se connecter
        txtPassword.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        try {
            Utilisateur utilisateur = authService.authentifier(email, password);

            if (utilisateur != null) {
                ouvrirDashboard(utilisateur);
            } else {
                showError("Email ou mot de passe incorrect");
            }

        } catch (Exception e) {
            showError("Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResetPassword() {
        try {
            // CORRECTION ICI : Chemin correct pour votre projet
            URL fxmlUrl = getClass().getResource("/com/example/gestionbibliotheque/views/reset_password.fxml");

            if (fxmlUrl == null) {
                showAlert("Information",
                        "Fonctionnalité à venir",
                        "La réinitialisation de mot de passe sera disponible prochainement.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 400, 300));
            stage.setTitle("Réinitialisation du mot de passe");
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            // Mode dégradé : afficher un message simple
            showAlert("Information",
                    "Fonctionnalité à venir",
                    "La réinitialisation de mot de passe sera disponible prochainement.\n\n" +
                            "Pour le moment, contactez l'administrateur.");
        }
    }

    private void ouvrirDashboard(Utilisateur utilisateur) {
        try {
            // CORRECTION ICI : Chemin correct pour dashboard
            URL fxmlUrl = getClass().getResource("/com/example/gestionbibliotheque/views/dashboard.fxml");

            if (fxmlUrl == null) {
                showAlert("Erreur",
                        "Interface manquante",
                        "Le fichier dashboard.fxml n'a pas été trouvé.\n" +
                                "Utilisation de l'interface de secours.");

                // Interface de secours
                Stage stage = (Stage) btnLogin.getScene().getWindow();
                VBox vbox = new VBox(20);
                vbox.setPadding(new javafx.geometry.Insets(50));
                vbox.getChildren().addAll(
                        new Label("Bienvenue " + utilisateur.getEmail()),
                        new Label("Tableau de bord en cours de développement"),
                        new Button("Déconnexion")
                );
                stage.setScene(new Scene(vbox, 800, 600));
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setUtilisateurConnecte(utilisateur);

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 800));
            stage.setTitle("Tableau de Bord - Gestion Bibliothèque");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors du chargement du tableau de bord");
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}