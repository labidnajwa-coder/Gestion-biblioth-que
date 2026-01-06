package com.example.gestionbibliotheque.service;

import com.example.gestionbibliotheque.dao.UtilisateurDAO;
import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Bibliothecaire;
import com.example.gestionbibliotheque.model.Administrateur;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {
    private UtilisateurDAO utilisateurDAO;
    private static Utilisateur utilisateurConnecte;

    public AuthService() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public Utilisateur authentifier(String email, String motDePasse) {
        String motDePasseHash = hashPassword(motDePasse);
        utilisateurConnecte = utilisateurDAO.findByEmailAndPassword(email, motDePasseHash);
        return utilisateurConnecte;
    }

    public boolean creerCompte(Utilisateur utilisateur) {
        // Hasher le mot de passe
        String motDePasseHash = hashPassword(utilisateur.getMotDePasse());
        utilisateur.setMotDePasse(motDePasseHash);

        // Définir la date de création
        utilisateur.setDateCreation(java.time.LocalDate.now());

        // Sauvegarder l'utilisateur
        int id = utilisateurDAO.save(utilisateur);
        return id > 0;
    }

    public boolean reinitialiserMotDePasse(String email) {
        // Générer un token temporaire
        String token = generateResetToken();

        // Sauvegarder le token
        utilisateurDAO.saveResetToken(email, token);

        // Envoyer email (simulation)
        sendResetEmail(email, token);

        return true;
    }

    public boolean changerMotDePasse(String token, String nouveauMotDePasse) {
        String email = utilisateurDAO.findEmailByToken(token);
        if (email != null) {
            String hash = hashPassword(nouveauMotDePasse);
            boolean success = utilisateurDAO.updatePassword(
                    utilisateurDAO.findByEmail(email).getId(),
                    hash
            );

            if (success) {
                utilisateurDAO.clearResetToken(email);
            }

            return success;
        }
        return false;
    }

    public boolean modifierProfil(Utilisateur utilisateur) {
        return utilisateurDAO.update(utilisateur);
    }

    public boolean verifierEmailExiste(String email) {
        return utilisateurDAO.findByEmail(email) != null;
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static String getRoleUtilisateurConnecte() {
        return utilisateurConnecte != null ? utilisateurConnecte.getRole() : null;
    }

    public static boolean estAdministrateur() {
        return "ADMINISTRATEUR".equals(getRoleUtilisateurConnecte());
    }

    public static boolean estBibliothecaire() {
        return "BIBLIOTHECAIRE".equals(getRoleUtilisateurConnecte());
    }

    public static boolean estAdherent() {
        return "ADHERENT".equals(getRoleUtilisateurConnecte());
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private String generateResetToken() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    private void sendResetEmail(String email, String token) {
        // Simulation d'envoi d'email
        System.out.println("Email envoyé à " + email + " avec token: " + token);
        System.out.println("Lien de réinitialisation: http://localhost:8080/reset-password?token=" + token);
    }
}