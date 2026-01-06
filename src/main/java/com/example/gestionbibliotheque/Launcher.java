package com.example.gestionbibliotheque;

import javafx.application.Application;

import static javafx.application.Application.launch;

public class Launcher {
    public static void main(String[] args) {
        // Vérifier la présence du driver MySQL
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé avec succès");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver MySQL non trouvé");
            System.err.println("Veuillez ajouter le driver MySQL au classpath");
            System.exit(1);
        }

        launch(args);
    }
}
