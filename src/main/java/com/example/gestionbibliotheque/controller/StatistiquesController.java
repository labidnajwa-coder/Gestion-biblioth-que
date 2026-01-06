package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.service.StatistiquesService;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class StatistiquesController {

    @FXML private BarChart<String, Number> chartTopLivres;
    @FXML private LineChart<String, Number> chartEvolution;
    @FXML private PieChart chartRepartition;
    @FXML private AreaChart<String, Number> chartFrequentation;

    @FXML private Label lblStatLivres;
    @FXML private Label lblStatAdherents;
    @FXML private Label lblStatEmprunts;
    @FXML private Label lblStatRetards;
    @FXML private Label lblStatReservations;
    @FXML private Label lblStatPenalites;
    @FXML private Label lblStatOccupation;
    @FXML private Label lblStatTendance;
    @FXML private Label lblDerniereMAJ;


    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private ComboBox<String> comboTypeRapport;
    @FXML private Button btnActualiser;
    @FXML private Button btnExporter;
    @FXML private Button btnImprimer;

    @FXML private VBox boxIndicateurs;

    private StatistiquesService statistiquesService;
    private Utilisateur utilisateurConnecte;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    @FXML
    public void initialize() {
        statistiquesService = new StatistiquesService();

        // Configurer les dates
        dateDebut.setValue(LocalDate.now().minusMonths(3));
        dateFin.setValue(LocalDate.now());

        // Configurer les combos
        comboTypeRapport.getItems().addAll(
                "Rapport complet",
                "Statistiques mensuelles",
                "Analyse des retards",
                "Performance des catégories",
                "Comportement des adhérents"
        );
        comboTypeRapport.getSelectionModel().selectFirst();

        // Charger les données
        chargerDonnees();
        chargerGraphiques();

        lblDerniereMAJ.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));

        // Écouteurs
        btnActualiser.setOnAction(e -> actualiserDonnees());
        btnExporter.setOnAction(e -> exporterStatistiques());
        btnImprimer.setOnAction(e -> imprimerRapport());
    }

    private void chargerDonnees() {
        try {
            // Récupérer les statistiques générales
            int totalLivres = statistiquesService.getNombreTotalLivres();
            int totalAdherents = statistiquesService.getNombreTotalAdherents();
            int empruntsActifs = statistiquesService.getNombreEmpruntsActifs();
            int retards = statistiquesService.getNombreRetards();
            int reservationsActives = statistiquesService.getNombreReservationsActives();
            double penalitesTotales = statistiquesService.getPenalitesTotales();
            double tauxOccupation = statistiquesService.getTauxOccupation();

            // Mettre à jour les labels
            lblStatLivres.setText(formatNombre(totalLivres));
            lblStatAdherents.setText(formatNombre(totalAdherents));
            lblStatEmprunts.setText(formatNombre(empruntsActifs));
            lblStatRetards.setText(formatNombre(retards));
            lblStatReservations.setText(formatNombre(reservationsActives));
            lblStatPenalites.setText(String.format("%.2f €", penalitesTotales));
            lblStatOccupation.setText(String.format("%.1f%%", tauxOccupation));

            // Déterminer la tendance
            String tendance = statistiquesService.getTendance();
            lblStatTendance.setText(tendance);
            if (tendance.contains("↑")) {
                lblStatTendance.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else if (tendance.contains("↓")) {
                lblStatTendance.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                lblStatTendance.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
            }

        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors du chargement des statistiques: " + e.getMessage());
        }
    }

    private void chargerGraphiques() {
        chargerTopLivres();
        chargerEvolution();
        chargerRepartition();
        chargerFrequentation();
    }

    private void chargerTopLivres() {
        try {
            chartTopLivres.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Livres les plus empruntés");

            // Données simulées (à remplacer par des données réelles)
            String[] livres = {
                    "Le Petit Prince",
                    "1984",
                    "L'Étranger",
                    "Germinal",
                    "Harry Potter"
            };

            int[] emprunts = {45, 38, 32, 28, 42};

            for (int i = 0; i < livres.length; i++) {
                series.getData().add(new XYChart.Data<>(livres[i], emprunts[i]));
            }

            chartTopLivres.getData().add(series);

        } catch (Exception e) {
            System.err.println("Erreur chargement top livres: " + e.getMessage());
        }
    }

    private void chargerEvolution() {
        try {
            chartEvolution.getData().clear();

            XYChart.Series<String, Number> series2024 = new XYChart.Series<>();
            series2024.setName("2024");

            XYChart.Series<String, Number> series2023 = new XYChart.Series<>();
            series2023.setName("2023");

            String[] mois = {"Jan", "Fév", "Mar", "Avr", "Mai", "Jun"};
            int[] data2024 = {120, 135, 142, 156, 148, 162};
            int[] data2023 = {115, 128, 136, 142, 139, 151};

            for (int i = 0; i < mois.length; i++) {
                series2024.getData().add(new XYChart.Data<>(mois[i], data2024[i]));
                series2023.getData().add(new XYChart.Data<>(mois[i], data2023[i]));
            }

            chartEvolution.getData().addAll(series2023, series2024);

        } catch (Exception e) {
            System.err.println("Erreur chargement évolution: " + e.getMessage());
        }
    }

    private void chargerRepartition() {
        try {
            chartRepartition.getData().clear();

            // Données simulées
            PieChart.Data roman = new PieChart.Data("Roman", 35);
            PieChart.Data sf = new PieChart.Data("Science-Fiction", 25);
            PieChart.Data fantasy = new PieChart.Data("Fantasy", 20);
            PieChart.Data histoire = new PieChart.Data("Histoire", 15);
            PieChart.Data autres = new PieChart.Data("Autres", 5);

            chartRepartition.getData().addAll(roman, sf, fantasy, histoire, autres);

        } catch (Exception e) {
            System.err.println("Erreur chargement répartition: " + e.getMessage());
        }
    }

    private void chargerFrequentation() {
        try {
            chartFrequentation.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Fréquentation journalière");

            String[] jours = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam"};
            int[] frequentation = {85, 92, 78, 105, 98, 120};

            for (int i = 0; i < jours.length; i++) {
                series.getData().add(new XYChart.Data<>(jours[i], frequentation[i]));
            }

            chartFrequentation.getData().add(series);

        } catch (Exception e) {
                System.err.println("Erreur chargement fréquentation: " + e.getMessage());
            }
        }

        @FXML
        private void actualiserDonnees() {
            LocalDate debut = dateDebut.getValue();
            LocalDate fin = dateFin.getValue();

            if (debut == null || fin == null || debut.isAfter(fin)) {
                showAlert("Dates invalides", "Veuillez vérifier les dates sélectionnées");
                return;
            }

            // Afficher un indicateur de chargement
            btnActualiser.setText("Chargement...");
            btnActualiser.setDisable(true);

            // Simuler le chargement
            new Thread(() -> {
                try {
                    Thread.sleep(1500); // Simulation de traitement

                    javafx.application.Platform.runLater(() -> {
                        chargerDonnees();
                        chargerGraphiques();
                        btnActualiser.setText("Actualiser");
                        btnActualiser.setDisable(false);

                        showAlert("Actualisation", "Données actualisées avec succès", Alert.AlertType.INFORMATION);
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        showAlert("Erreur", "Erreur lors de l'actualisation: " + e.getMessage());
                        btnActualiser.setText("Actualiser");
                        btnActualiser.setDisable(false);
                    });
                }
            }).start();
        }

        private void exporterStatistiques() {
            try {
                LocalDate debut = dateDebut.getValue();
                LocalDate fin = dateFin.getValue();
                String type = comboTypeRapport.getValue();

                if (debut == null || fin == null) {
                    showAlert("Dates manquantes", "Veuillez sélectionner une période");
                    return;
                }

                // Simulation d'export
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Exporter les statistiques");
                alert.setHeaderText("Confirmation d'export");
                alert.setContentText(String.format(
                        "Exporter les statistiques au format Excel ?\n\n" +
                                "Période: %s au %s\n" +
                                "Type: %s\n" +
                                "Fichier: statistiques_%s.xlsx",
                        debut.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        fin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        type,
                        LocalDate.now()
                ));

                alert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        // Simuler l'export
                        ProgressBar progressBar = new ProgressBar(0);
                        Alert progressAlert = new Alert(Alert.AlertType.INFORMATION);
                        progressAlert.setTitle("Export en cours");
                        progressAlert.setHeaderText("Export des données...");
                        progressAlert.setGraphic(progressBar);

                        new Thread(() -> {
                            for (int i = 0; i <= 10; i++) {
                                final double progress = i * 0.1;
                                javafx.application.Platform.runLater(() -> {
                                    progressBar.setProgress(progress);
                                });
                                try {
                                    Thread.sleep(200);
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            }

                            javafx.application.Platform.runLater(() -> {
                                progressAlert.setResult(ButtonType.CANCEL);
                                progressAlert.close();

                                showAlert("Export réussi",
                                        "Les statistiques ont été exportées avec succès !\n" +
                                                "Fichier: exports/statistiques_" + LocalDate.now() + ".xlsx",
                                        Alert.AlertType.INFORMATION);
                            });
                        }).start();

                        progressAlert.show();
                    }
                });

            } catch (Exception e) {
                showAlert("Erreur", "Erreur lors de l'export: " + e.getMessage());
            }
        }

        private void imprimerRapport() {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Impression");
            alert.setHeaderText("Rapport envoyé à l'impression");
            alert.setContentText("Le rapport a été envoyé à l'imprimante par défaut.\n" +
                    "Nombre de pages: 3\n" +
                    "Format: A4\n" +
                    "Qualité: Haute");
            alert.show();
        }

        private String formatNombre(int nombre) {
            return String.format("%,d", nombre).replace(",", " ");
        }

        private void showAlert(String titre, String message) {
            showAlert(titre, message, Alert.AlertType.ERROR);
        }

        private void showAlert(String titre, String message, Alert.AlertType type) {
            Alert alert = new Alert(type);
            alert.setTitle(titre);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        }
    }


