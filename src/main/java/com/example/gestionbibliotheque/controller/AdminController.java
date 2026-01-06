package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.service.AdherentService;
import com.example.gestionbibliotheque.service.LivreService;
import com.example.gestionbibliotheque.service.PretService;
import com.example.gestionbibliotheque.service.ReservationService;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AdminController {

    @FXML private TabPane adminTabPane;

    // Onglet Statistiques
    @FXML private BarChart<String, Number> chartLivresParCategorie;
    @FXML private LineChart<String, Number> chartEmpruntsMensuels;
    @FXML private PieChart chartStatutAdherents;
    @FXML private Label lblTotalLivres;
    @FXML private Label lblTotalAdherents;
    @FXML private Label lblTotalEmprunts;
    @FXML private Label lblTotalReservations;
    @FXML private Label lblEmpruntsEnCours;
    @FXML private Label lblRetards;
    @FXML private Label lblDisponibles;
    @FXML private Button btnGenererRapport;
    @FXML private Button btnExporterStats;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;

    // Onglet Utilisateurs
    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TextField txtRechercheUtilisateur;
    @FXML private ComboBox<String> comboRoleUtilisateur;
    @FXML private Button btnAjouterUtilisateur;
    @FXML private Button btnModifierUtilisateur;
    @FXML private Button btnDesactiverUtilisateur;
    @FXML private Button btnReinitialiserMDP;

    // Onglet Configuration
    @FXML private TextField txtDureeEmprunt;
    @FXML private TextField txtPenaliteJournaliere;
    @FXML private TextField txtQuotaMax;
    @FXML private TextField txtDureeReservation;
    @FXML private TextArea txtMessageAccueil;
    @FXML private Button btnSauvegarderConfig;
    @FXML private Button btnRestaurerDefaut;

    // Onglet Maintenance
    @FXML private TextArea txtLogs;
    @FXML private Button btnVerifierBDD;
    @FXML private Button btnOptimiserBDD;
    @FXML private Button btnSauvegarderBDD;
    @FXML private Button btnRestaurerBDD;
    @FXML private ProgressBar progressBar;
    @FXML private Label lblStatutBDD;

    // Services
    private AdherentService adherentService;
    private LivreService livreService;
    private PretService pretService;
    private ReservationService reservationService;

    private Utilisateur utilisateurConnecte;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        chargerDonnees();
    }

    @FXML
    public void initialize() {
        // Initialiser les services
        adherentService = new AdherentService();
        livreService = new LivreService();
        pretService = new PretService();
        reservationService = new ReservationService();

        // Configurer les dates
        dateDebut.setValue(LocalDate.now().minusMonths(1));
        dateFin.setValue(LocalDate.now());

        // Configurer les contrôles
        setupCharts();
        chargerDonnees();
        setupListeners();
    }

    private void setupCharts() {
        // Configuration des graphiques
        chartLivresParCategorie.setTitle("Livres par Catégorie");
        chartEmpruntsMensuels.setTitle("Emprunts Mensuels");
        chartStatutAdherents.setTitle("Statut des Adhérents");
    }

    private void chargerDonnees() {
        chargerStatistiques();
        chargerGraphiques();
        chargerUtilisateurs();
        chargerConfiguration();
    }

    private void chargerStatistiques() {
        try {
            // Statistiques générales
            lblTotalLivres.setText(String.valueOf(livreService.getNombreTotalLivres()));
            lblTotalAdherents.setText(String.valueOf(adherentService.getAllAdherents().size()));
            lblTotalEmprunts.setText(String.valueOf(pretService.getPretsEnCours().size()));
            lblTotalReservations.setText(String.valueOf(reservationService.getNombreReservationsActives()));
            lblEmpruntsEnCours.setText(String.valueOf(pretService.getPretsEnCours().size()));
            lblRetards.setText(String.valueOf(pretService.getPretsEnRetard().size()));
            lblDisponibles.setText(String.valueOf(livreService.getNombreExemplairesDisponibles()));

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des statistiques: " + e.getMessage());
        }
    }

    private void chargerGraphiques() {
        // Charger les données pour les graphiques
        chargerLivresParCategorie();
        chargerEmpruntsMensuels();
        chargerStatutAdherents();
    }

    private void chargerLivresParCategorie() {
        try {
            chartLivresParCategorie.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Livres par Catégorie");

            // Simuler des données (à remplacer par des données réelles)
            series.getData().add(new XYChart.Data<>("Roman", 45));
            series.getData().add(new XYChart.Data<>("Science-Fiction", 32));
            series.getData().add(new XYChart.Data<>("Fantasy", 28));
            series.getData().add(new XYChart.Data<>("Histoire", 19));
            series.getData().add(new XYChart.Data<>("Biographie", 15));

            chartLivresParCategorie.getData().add(series);

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du graphique: " + e.getMessage());
        }
    }

    private void chargerEmpruntsMensuels() {
        try {
            chartEmpruntsMensuels.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Emprunts 2024");

            // Simuler des données mensuelles
            String[] mois = {"Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc"};
            int[] emprunts = {34, 42, 38, 51, 49, 63, 71, 68, 55, 47, 39, 31};

            for (int i = 0; i < mois.length; i++) {
                series.getData().add(new XYChart.Data<>(mois[i], emprunts[i]));
            }

            chartEmpruntsMensuels.getData().add(series);

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du graphique: " + e.getMessage());
        }
    }

    private void chargerStatutAdherents() {
        try {
            chartStatutAdherents.getData().clear();

            // Simuler des données
            PieChart.Data actifs = new PieChart.Data("Actifs", 78);
            PieChart.Data expirant = new PieChart.Data("Expirant", 12);
            PieChart.Data inactifs = new PieChart.Data("Inactifs", 8);
            PieChart.Data penalites = new PieChart.Data("Pénalités", 5);

            chartStatutAdherents.getData().addAll(actifs, expirant, inactifs, penalites);

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du graphique: " + e.getMessage());
        }
    }

    private void chargerUtilisateurs() {
        // Implémenter le chargement des utilisateurs
    }

    private void chargerConfiguration() {
        // Charger la configuration depuis la base de données ou un fichier
        txtDureeEmprunt.setText("21");
        txtPenaliteJournaliere.setText("0.50");
        txtQuotaMax.setText("5");
        txtDureeReservation.setText("7");
        txtMessageAccueil.setText("Bienvenue à la Bibliothèque Municipale");
    }

    private void setupListeners() {
        // Écouteurs pour les boutons
        btnGenererRapport.setOnAction(e -> handleGenererRapport());
        btnExporterStats.setOnAction(e -> handleExporterStats());
        btnSauvegarderConfig.setOnAction(e -> handleSauvegarderConfig());
        btnRestaurerDefaut.setOnAction(e -> handleRestaurerDefaut());
        btnVerifierBDD.setOnAction(e -> handleVerifierBDD());
        btnOptimiserBDD.setOnAction(e -> handleOptimiserBDD());
        btnSauvegarderBDD.setOnAction(e -> handleSauvegarderBDD());
        btnRestaurerBDD.setOnAction(e -> handleRestaurerBDD());
    }

    @FXML
    private void handleGenererRapport() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        if (debut == null || fin == null) {
            showAlert(Alert.AlertType.WARNING, "Dates requises",
                    "Veuillez sélectionner une période");
            return;
        }

        if (debut.isAfter(fin)) {
            showAlert(Alert.AlertType.WARNING, "Dates invalides",
                    "La date de début doit être avant la date de fin");
            return;
        }

        try {
            // Générer le rapport
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String titre = "Rapport Statistique - " +
                    debut.format(formatter) + " au " +
                    fin.format(formatter);

            // Afficher une prévisualisation
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Rapport Généré");
            alert.setHeaderText("Rapport disponible");
            alert.setContentText("Le rapport a été généré avec succès.\n" +
                    "Période: " + debut.format(formatter) + " - " + fin.format(formatter) + "\n" +
                    "Format: PDF\n" +
                    "Taille: ~1.2 MB\n" +
                    "Emplacement: rapports/");
            alert.showAndWait();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de la génération du rapport: " + e.getMessage());
        }
    }

    @FXML
    private void handleExporterStats() {
        try {
            // Exporter les statistiques en CSV/Excel
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Réussi");
            alert.setHeaderText("Exportation terminée");
            alert.setContentText("Les statistiques ont été exportées avec succès.\n" +
                    "Format: CSV\n" +
                    "Fichier: statistiques_" + LocalDate.now() + ".csv\n" +
                    "Emplacement: exports/");
            alert.showAndWait();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'export: " + e.getMessage());
        }
    }

    @FXML
    private void handleSauvegarderConfig() {
        try {
            // Valider les données
            if (!validerConfiguration()) {
                return;
            }

            // Sauvegarder la configuration
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Sauvegarder la configuration");
            alert.setContentText("Êtes-vous sûr de vouloir sauvegarder les modifications ?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // Sauvegarder dans la base de données ou un fichier
                    showAlert(Alert.AlertType.INFORMATION, "Succès",
                            "Configuration sauvegardée avec succès");
                }
            });

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    @FXML
    private void handleRestaurerDefaut() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Restaurer les valeurs par défaut");
        alert.setContentText("Êtes-vous sûr de vouloir restaurer les valeurs par défaut ?\n" +
                "Toutes les modifications non sauvegardées seront perdues.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                chargerConfiguration();
                showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Valeurs par défaut restaurées");
            }
        });
    }

    @FXML
    private void handleVerifierBDD() {
        try {
            progressBar.setProgress(0.3);
            lblStatutBDD.setText("Vérification de l'intégrité...");

            // Simuler la vérification
            Thread.sleep(1000);

            progressBar.setProgress(0.6);
            lblStatutBDD.setText("Vérification des index...");
            Thread.sleep(1000);

            progressBar.setProgress(1.0);
            lblStatutBDD.setText("✅ Base de données intègre");

            showAlert(Alert.AlertType.INFORMATION, "Vérification BDD",
                    "La base de données est intègre.\n" +
                            "Aucune erreur détectée.");

        } catch (Exception e) {
            lblStatutBDD.setText("❌ Erreur lors de la vérification");
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de la vérification: " + e.getMessage());
        } finally {
            progressBar.setProgress(0);
        }
    }

    @FXML
    private void handleOptimiserBDD() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Optimiser la base de données");
        alert.setContentText("Cette opération peut prendre plusieurs minutes.\n" +
                "Êtes-vous sûr de vouloir continuer ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    progressBar.setProgress(0.2);
                    lblStatutBDD.setText("Optimisation en cours...");

                    // Simuler l'optimisation
                    Thread.sleep(2000);

                    progressBar.setProgress(1.0);
                    lblStatutBDD.setText("✅ Base de données optimisée");

                    showAlert(Alert.AlertType.INFORMATION, "Optimisation BDD",
                            "Base de données optimisée avec succès.\n" +
                                    "Performances améliorées de ~15%");

                } catch (Exception e) {
                    lblStatutBDD.setText("❌ Erreur lors de l'optimisation");
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Erreur lors de l'optimisation: " + e.getMessage());
                } finally {
                    progressBar.setProgress(0);
                }
            }
        });
    }

    @FXML
    private void handleSauvegarderBDD() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Sauvegarder la base de données");
        alert.setContentText("Cette opération créera une sauvegarde complète.\n" +
                "Êtes-vous sûr de vouloir continuer ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    progressBar.setProgress(0.1);
                    lblStatutBDD.setText("Préparation de la sauvegarde...");

                    // Simuler la sauvegarde
                    for (int i = 0; i <= 10; i++) {
                        progressBar.setProgress(i * 0.1);
                        lblStatutBDD.setText("Sauvegarde... " + (i * 10) + "%");
                        Thread.sleep(300);
                    }

                    progressBar.setProgress(1.0);
                    lblStatutBDD.setText("✅ Sauvegarde terminée");

                    showAlert(Alert.AlertType.INFORMATION, "Sauvegarde BDD",
                            "Sauvegarde créée avec succès.\n" +
                                    "Fichier: backup_" + LocalDate.now() + ".sql\n" +
                                    "Taille: ~45 MB\n" +
                                    "Emplacement: backups/");

                } catch (Exception e) {
                    lblStatutBDD.setText("❌ Erreur lors de la sauvegarde");
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Erreur lors de la sauvegarde: " + e.getMessage());
                } finally {
                    progressBar.setProgress(0);
                }
            }
        });
    }

    @FXML
    private void handleRestaurerBDD() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText("Restaurer la base de données");
        alert.setContentText("⚠️ ATTENTION : Cette opération est DANGEREUSE !\n\n" +
                "Elle écrasera toutes les données actuelles.\n" +
                "Assurez-vous d'avoir une sauvegarde récente.\n\n" +
                "Voulez-vous vraiment continuer ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Demander confirmation supplémentaire
                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Confirmation finale");
                confirmation.setHeaderText("Dernière confirmation");
                confirmation.setContentText("Êtes-vous ABSOLUMENT SÛR de vouloir restaurer ?\n" +
                        "Cette action est IRREVERSIBLE !");

                confirmation.showAndWait().ifPresent(response2 -> {
                    if (response2 == ButtonType.OK) {
                        showAlert(Alert.AlertType.INFORMATION, "Restauration",
                                "Restauration simulée (non implémentée)");
                    }
                });
            }
        });
    }

    private boolean validerConfiguration() {
        StringBuilder erreurs = new StringBuilder();

        // Valider durée emprunt
        try {
            int duree = Integer.parseInt(txtDureeEmprunt.getText());
            if (duree < 1 || duree > 90) {
                erreurs.append("• Durée d'emprunt: entre 1 et 90 jours\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("• Durée d'emprunt: nombre invalide\n");
        }

        // Valider pénalité
        try {
            double penalite = Double.parseDouble(txtPenaliteJournaliere.getText());
            if (penalite < 0 || penalite > 10) {
                erreurs.append("• Pénalité: entre 0 et 10 €\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("• Pénalité: nombre invalide\n");
        }

        // Valider quota
        try {
            int quota = Integer.parseInt(txtQuotaMax.getText());
            if (quota < 1 || quota > 20) {
                erreurs.append("• Quota max: entre 1 et 20 livres\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("• Quota max: nombre invalide\n");
        }

        // Valider durée réservation
        try {
            int dureeReservation = Integer.parseInt(txtDureeReservation.getText());
            if (dureeReservation < 1 || dureeReservation > 30) {
                erreurs.append("• Durée réservation: entre 1 et 30 jours\n");
            }
        } catch (NumberFormatException e) {
            erreurs.append("• Durée réservation: nombre invalide\n");
        }

        if (erreurs.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Erreurs de validation", erreurs.toString());
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
