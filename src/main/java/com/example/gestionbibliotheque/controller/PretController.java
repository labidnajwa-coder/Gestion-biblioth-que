package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.*;
import com.example.gestionbibliotheque.service.PretService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PretController {

    // Onglets
    @FXML private Tab tabNouveauPret;
    @FXML private Tab tabRetour;
    @FXML private Tab tabRenouvellement;
    @FXML private Tab tabPretsEnCours;
    @FXML private TabPane tabPane;

    // --- NOUVEAU PRÊT ---
    @FXML private TextField txtNumeroAdherent;
    @FXML private TextField txtNomAdherent;
    @FXML private TextField txtCodeLivre;
    @FXML private TextField txtTitreLivre;
    @FXML private Button btnScannerAdherent;
    @FXML private Button btnScannerLivre;
    @FXML private Button btnRechercherAdherent;
    @FXML private Button btnRechercherLivre;
    @FXML private Button btnValiderPret;
    @FXML private Label lblInfoAdherent;
    @FXML private Label lblInfoLivre;
    @FXML private Label lblMessagePret;

    // --- RETOUR ---
    @FXML private TextField txtCodeRetour;
    @FXML private TextField txtInfoRetour;
    @FXML private Label lblDetailsRetour;
    @FXML private Label lblPenaliteRetour;
    @FXML private Button btnScannerRetour;
    @FXML private Button btnValiderRetour;

    // --- RENOUVELLEMENT ---
    @FXML private TextField txtCodeRenouveler;
    @FXML private TextField txtInfoRenouveler;
    @FXML private Label lblDetailsRenouveler;
    @FXML private Button btnScannerRenouveler;
    @FXML private Button btnRenouveler;

    // --- PRÊTS EN COURS ---
    @FXML private TableView<Emprunt> tablePretsEnCours;
    @FXML private TableColumn<Emprunt, String> colAdherentPret;
    @FXML private TableColumn<Emprunt, String> colLivrePret;
    @FXML private TableColumn<Emprunt, LocalDate> colDateEmprunt;
    @FXML private TableColumn<Emprunt, LocalDate> colDateRetour;
    @FXML private TableColumn<Emprunt, String> colStatutPret;
    @FXML private TextField txtRecherchePret;
    @FXML private Button btnFiltrerPrets;
    @FXML private Button btnExporterPrets;

    private PretService pretService;
    private ObservableList<Emprunt> pretsList;
    private Utilisateur utilisateurConnecte;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    @FXML
    public void initialize() {
        pretService = new PretService();
        pretsList = FXCollections.observableArrayList();

        setupTables();
        loadPretsEnCours();
        setupListeners();
        clearAllFields();
    }

    private void setupTables() {
        // Table prêts en cours
        colAdherentPret.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getAdherent().getNomComplet()));
        colLivrePret.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getExemplaire().getLivre().getTitre()));
        colDateEmprunt.setCellValueFactory(new PropertyValueFactory<>("dateEmprunt"));
        colDateRetour.setCellValueFactory(new PropertyValueFactory<>("dateRetourPrevu"));

        // Formatage des dates
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colDateEmprunt.setCellFactory(column -> new TableCell<Emprunt, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                }
            }
        });

        colDateRetour.setCellFactory(column -> new TableCell<Emprunt, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                    if (date.isBefore(LocalDate.now())) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if (date.isBefore(LocalDate.now().plusDays(3))) {
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });

        // Colonne statut
        colStatutPret.setCellFactory(column -> new TableCell<Emprunt, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Emprunt emprunt = (Emprunt) getTableRow().getItem();
                    if (emprunt.estEnRetard()) {
                        setText("RETARD");
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-background-color: #ffe6e6;");
                    } else if (emprunt.isProlonge()) {
                        setText("PROLONGÉ");
                        setStyle("-fx-text-fill: blue; -fx-font-weight: bold;");
                    } else {
                        setText("EN COURS");
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tablePretsEnCours.setItems(pretsList);
    }

    private void setupListeners() {
        // Changement d'onglet
        tabPane.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) -> {
                    if (newTab == tabNouveauPret) {
                        clearPretFields();
                    } else if (newTab == tabRetour) {
                        clearRetourFields();
                    } else if (newTab == tabRenouvellement) {
                        clearRenouvellementFields();
                    }
                }
        );

        // Recherche adhérent en temps réel
        txtNumeroAdherent.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() >= 3) {
                rechercherAdherent(newVal);
            }
        });

        // Recherche livre en temps réel
        txtCodeLivre.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() >= 3) {
                rechercherLivre(newVal);
            }
        });
    }

    // --- MÉTHODES NOUVEAU PRÊT ---
    @FXML
    private void handleRechercherAdherent() {
        String numero = txtNumeroAdherent.getText().trim();
        if (!numero.isEmpty()) {
            rechercherAdherent(numero);
        }
    }

    private void rechercherAdherent(String numero) {
        try {
            Adherent adherent = pretService.rechercherAdherent(numero);
            if (adherent != null) {
                txtNomAdherent.setText(adherent.getNomComplet());
                lblInfoAdherent.setText("✓ Adhérent valide - " +
                        (adherent.estEligible() ? "Éligible" : "Non éligible"));
                lblInfoAdherent.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else {
                txtNomAdherent.clear();
                lblInfoAdherent.setText("✗ Adhérent non trouvé");
                lblInfoAdherent.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            }
        } catch (Exception e) {
            showMessage("Erreur recherche adhérent: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleRechercherLivre() {
        String code = txtCodeLivre.getText().trim();
        if (!code.isEmpty()) {
            rechercherLivre(code);
        }
    }

    private void rechercherLivre(String code) {
        try {
            Exemplaire exemplaire = pretService.rechercherExemplaire(code);
            if (exemplaire != null) {
                Livre livre = exemplaire.getLivre();
                txtTitreLivre.setText(livre.getTitre() + " - " + livre.getAuteur());
                lblInfoLivre.setText("✓ " + (exemplaire.estDisponible() ?
                        "Disponible" : "Non disponible"));
                lblInfoLivre.setStyle(exemplaire.estDisponible() ?
                        "-fx-text-fill: green; -fx-font-weight: bold;" :
                        "-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                txtTitreLivre.clear();
                lblInfoLivre.setText("✗ Exemplaire non trouvé");
                lblInfoLivre.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            }
        } catch (Exception e) {
            showMessage("Erreur recherche livre: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleValiderPret() {
        String numeroAdherent = txtNumeroAdherent.getText().trim();
        String codeLivre = txtCodeLivre.getText().trim();

        if (numeroAdherent.isEmpty() || codeLivre.isEmpty()) {
            showMessage("Veuillez saisir le numéro d'adhérent et le code du livre", "error");
            return;
        }

        try {
            Emprunt emprunt = pretService.creerEmprunt(numeroAdherent, codeLivre);
            if (emprunt != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                String message = String.format(
                        "✅ Emprunt enregistré avec succès !\n\n" +
                                "Adhérent: %s\n" +
                                "Livre: %s\n" +
                                "Date d'emprunt: %s\n" +
                                "Retour avant: %s\n\n" +
                                "N'oubliez pas de remettre la carte !",
                        emprunt.getAdherent().getNomComplet(),
                        emprunt.getExemplaire().getLivre().getTitre(),
                        emprunt.getDateEmprunt().format(formatter),
                        emprunt.getDateRetourPrevu().format(formatter)
                );

                showMessage(message, "success");
                clearPretFields();
                loadPretsEnCours();
                tabPane.getSelectionModel().select(tabPretsEnCours);
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "error");
        }
    }

    // --- MÉTHODES RETOUR ---
    @FXML
    private void handleValiderRetour() {
        String codeLivre = txtCodeRetour.getText().trim();

        if (codeLivre.isEmpty()) {
            showMessage("Veuillez scanner ou saisir le code du livre", "error");
            return;
        }

        try {
            Emprunt emprunt = pretService.enregistrerRetour(codeLivre);
            if (emprunt != null) {
                double penalite = emprunt.getPenalite();
                String message;

                if (penalite > 0) {
                    message = String.format(
                            "✅ Retour enregistré avec succès !\n" +
                                    "Pénalité pour retard: %.2f €\n\n" +
                                    "L'adhérent a été notifié.",
                            penalite
                    );
                } else {
                    message = "✅ Retour enregistré avec succès !\n" +
                            "Aucun retard constaté.";
                }

                lblDetailsRetour.setText(message);
                lblPenaliteRetour.setText(penalite > 0 ?
                        String.format("Pénalité: %.2f €", penalite) : "Aucune pénalité");
                lblPenaliteRetour.setStyle(penalite > 0 ?
                        "-fx-text-fill: red; -fx-font-weight: bold;" :
                        "-fx-text-fill: green; -fx-font-weight: bold;");

                // Actualiser les prêts
                loadPretsEnCours();
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "error");
        }
    }

    // --- MÉTHODES RENOUVELLEMENT ---
    @FXML
    private void handleRenouveler() {
        String codeLivre = txtCodeRenouveler.getText().trim();

        if (codeLivre.isEmpty()) {
            showMessage("Veuillez scanner ou saisir le code du livre", "error");
            return;
        }

        try {
            boolean success = pretService.renouvelerEmprunt(codeLivre);
            if (success) {
                showMessage("✅ Emprunt renouvelé avec succès !\n" +
                        "Nouvelle date de retour: +2 semaines", "success");
                clearRenouvellementFields();
                loadPretsEnCours();
            } else {
                showMessage("Impossible de renouveler l'emprunt", "error");
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "error");
        }
    }

    // --- MÉTHODES PRÊTS EN COURS ---
    private void loadPretsEnCours() {
        try {
            List<Emprunt> prets = pretService.getPretsEnCours();
            pretsList.setAll(prets);
        } catch (Exception e) {
            showMessage("Erreur chargement des prêts: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleFiltrerPrets() {
        String recherche = txtRecherchePret.getText().trim();
        if (recherche.isEmpty()) {
            loadPretsEnCours();
        } else {
            // Implémenter la recherche
        }
    }

    @FXML
    private void handleExporterPrets() {
        // Implémenter export PDF/Excel
        showMessage("Export des prêts en cours...", "info");
    }

    // --- MÉTHODES UTILITAIRES ---
    private void clearPretFields() {
        txtNumeroAdherent.clear();
        txtNomAdherent.clear();
        txtCodeLivre.clear();
        txtTitreLivre.clear();
        lblInfoAdherent.setText("");
        lblInfoLivre.setText("");
        lblMessagePret.setText("");
    }

    private void clearRetourFields() {
        txtCodeRetour.clear();
        txtInfoRetour.clear();
        lblDetailsRetour.setText("");
        lblPenaliteRetour.setText("");
    }

    private void clearRenouvellementFields() {
        txtCodeRenouveler.clear();
        txtInfoRenouveler.clear();
        lblDetailsRenouveler.setText("");
    }

    private void clearAllFields() {
        clearPretFields();
        clearRetourFields();
        clearRenouvellementFields();
    }

    private void showMessage(String message, String type) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(type.equals("error") ? "Erreur" :
                type.equals("success") ? "Succès" : "Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}


