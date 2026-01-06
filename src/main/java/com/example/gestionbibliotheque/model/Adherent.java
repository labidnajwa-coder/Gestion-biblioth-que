package com.example.gestionbibliotheque.model;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Adherent extends Utilisateur {
    private String numeroAdherent;
    private LocalDate dateInscription;
    private LocalDate dateExpiration;
    private String telephone;
    private String adresse;
    private int quotaMax = 5;
    private List<Emprunt> empruntsEnCours = new ArrayList<>();
    private double penalitesImpayees = 0;

    public Adherent(String nom, String prenom, String email, String telephone, String adresse) {
        super(nom, prenom, email, "ADHERENT");
        this.telephone = telephone;
        this.adresse = adresse;
        this.dateInscription = LocalDate.now();
        this.dateExpiration = dateInscription.plusYears(1);
        //genererNumeroAdherent();
        this.setMotDePasse(genererMotDePasseTemporaire());
    }

    // Constructeur avec ID (pour chargement depuis la base)
    public Adherent(int id, String nom, String prenom, String email, String telephone, String adresse) {
        super(id, nom, prenom, email, "ADHERENT");
        this.telephone = telephone;
        this.adresse = adresse;
        this.dateInscription = LocalDate.now();
        this.dateExpiration = dateInscription.plusYears(1);
    }

    public void genererNumeroAdherent() {
        this.numeroAdherent = "ADH" + String.format("%06d", this.getId());
    }


    public String getNumeroAdherent() { return numeroAdherent; }
    public void setNumeroAdherent(String numeroAdherent) { this.numeroAdherent = numeroAdherent; } // AJOUTER

    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; } // AJOUTER

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; } // AJOUTER

    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }
    public int getQuotaMax() { return quotaMax; }
    public List<Emprunt> getEmpruntsEnCours() { return empruntsEnCours; }
    public double getPenalitesImpayees() { return penalitesImpayees; }

    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setPenalitesImpayees(double penalites) { this.penalitesImpayees = penalites; }

    // Ajouter ces méthodes si elles manquent
    public void setEmpruntsEnCours(List<Emprunt> emprunts) { this.empruntsEnCours = emprunts; }
    public void setQuotaMax(int quota) { this.quotaMax = quota; }

    // Méthodes métier
    public boolean estEligible() {
        return actif &&
                LocalDate.now().isBefore(dateExpiration) &&
                empruntsEnCours.size() < quotaMax &&
                penalitesImpayees == 0;
    }

    public boolean peutEmprunter() {
        return estEligible();
    }

    public void ajouterEmprunt(Emprunt emprunt) {
        empruntsEnCours.add(emprunt);
    }

    public void retirerEmprunt(Emprunt emprunt) {
        empruntsEnCours.remove(emprunt);
    }

    public boolean aDesRetards() {
        return empruntsEnCours.stream()
                .anyMatch(Emprunt::estEnRetard);
    }

    private String genererMotDePasseTemporaire() {
        // Générer un mot de passe temporaire
        return "TempPass" + (int)(Math.random() * 10000);
    }


    @Override
    public boolean peutAcceder(String permission) {
        return permission.equals("CONSULTER_COMPTE") ||
                permission.equals("RESERVER_LIVRE");
    }
}