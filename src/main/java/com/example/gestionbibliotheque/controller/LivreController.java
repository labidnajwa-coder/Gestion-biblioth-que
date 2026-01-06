package com.example.gestionbibliotheque.controller;


import com.example.gestionbibliotheque.model.Livre;
import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.service.LivreService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class LivreController {

    @FXML private TableView<Livre> tableLivres;
    @FXML private TableColumn<Livre, String> colTitre;
    @FXML private TableColumn<Livre, String> colAuteur;
    @FXML private TableColumn<Livre, String> colEditeur;
    @FXML private TableColumn<Livre, String> colIsbn;
    @FXML private TableColumn<Livre, Integer> colAnnee;
    @FXML private TableColumn<Livre, String> colCategorie;
    @FXML private TableColumn<Livre, Integer> colExemplaires;
    @FXML private TableColumn<Livre, Integer> colDisponibles;

    @FXML private TextField txtRecherche;
    @FXML private ComboBox<String> comboCritere;
    @FXML private Button btnRechercher;

    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnDetails;

    // Formulaire
    @FXML private TextField txtTitre;
    @FXML private TextField txtAuteur;
    @FXML private TextField txtEditeur;
    @FXML private TextField txtIsbn;
    @FXML private TextField txtAnnee;
    @FXML private TextField txtCategorie;
    @FXML private TextArea txtResume;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnAnnuler;

    private LivreService livreService;
    private ObservableList<Livre> livresList;
    private Utilisateur utilisateurConnecte;
    private Livre livreSelectionne;

    // ... méthodes similaires à AdherentController
    // avec gestion spécifique aux livres
}

