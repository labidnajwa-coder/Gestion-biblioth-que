package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ResetPasswordController {

    @FXML private TextField txtEmail;
    @FXML private Button btnEnvoyer;
    @FXML private Button btnAnnuler;
    @FXML private Label lblMessage;

    private AuthService authService;

    @FXML
    public void initialize() {
        authService = new AuthService();
        lblMessage.setVisible(false);
    }

    @FXML
    private void handleEnvoyer() {
        String email = txtEmail.getText().trim();

        if (email.isEmpty()) {
            showMessage("Veuillez entrer votre email", "error");
            return;
        }

        try {
            boolean success = authService.reinitialiserMotDePasse(email);
            if (success) {
                showMessage("Email de réinitialisation envoyé ! Vérifiez votre boîte mail.", "success");
                btnEnvoyer.setDisable(true);
            } else {
                showMessage("Email non trouvé dans le système", "error");
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleAnnuler() {
        Stage stage = (Stage) btnAnnuler.getScene().getWindow();
        stage.close();
    }

    private void showMessage(String message, String type) {
        lblMessage.setText(message);
        lblMessage.setVisible(true);

        if (type.equals("success")) {
            lblMessage.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            lblMessage.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }
}