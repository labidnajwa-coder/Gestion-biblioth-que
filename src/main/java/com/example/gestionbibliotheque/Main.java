package com.example.gestionbibliotheque;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        System.out.println("🚀 Démarrage de l'application...");

        // Vérifier la connexion à la base de données
        com.example.gestionbibliotheque.dao.DatabaseConnection db =
                com.example.gestionbibliotheque.dao.DatabaseConnection.getInstance();

        if (!db.testConnection()) {
            showErrorDialog("Erreur de connexion",
                    "Impossible de se connecter à la base de données.\n" +
                            "Vérifiez que MySQL est démarré.");
            return;
        }

        System.out.println("📂 Chargement de auth.fxml...");

        // Charger la vue de connexion
        Parent root = FXMLLoader.load(
                getClass().getResource("/com/example/gestionbibliotheque/views/auth.fxml")
        );

        Scene scene = new Scene(root, 800, 600);

        // CORRECTION ICI : Chemin CSS correct
        URL cssUrl = getClass().getResource("/com/example/gestionbibliotheque/views/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
            System.out.println("✅ CSS chargé avec succès");
        } else {
            System.out.println("⚠️ CSS non trouvé - continuation sans CSS");
        }

        primaryStage.setTitle("Gestion Bibliothèque - Connexion");

        // CORRECTION ICI : Gestion de l'icône (optionnel)
        try {
            URL iconUrl = getClass().getResource("/com/example/gestionbibliotheque/views/images/library_icon.png");
            if (iconUrl != null) {
                primaryStage.getIcons().add(new Image(iconUrl.toExternalForm()));
                System.out.println("✅ Icône chargée");
            } else {
                System.out.println("⚠️ Icône non trouvée - continuation sans icône");
            }
        } catch (Exception e) {
            System.out.println("⚠️ Erreur lors du chargement de l'icône: " + e.getMessage());
        }

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();

        System.out.println("✅ Application démarrée avec succès!");
    }

    private void showErrorDialog(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // IMPORTANT : Ajoutez la méthode main() si elle n'existe pas
    public static void main(String[] args) {
        // Vérifier la présence du driver MySQL
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé avec succès");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver MySQL non trouvé");
            System.exit(1);
        }

        launch(args);
    }
}