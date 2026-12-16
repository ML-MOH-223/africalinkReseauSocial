package com.africalink.social.service;

import com.africalink.social.dao.UtilisateurDAO;
import com.africalink.social.model.StatutUtilisateur;
import com.africalink.social.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Logique métier d'inscription et de connexion avec hachage BCrypt strict.
 */
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+\\d\\s().-]{6,30}$");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int BCRYPT_ROUNDS = 12;

    private final UtilisateurDAO utilisateurDAO;

    public AuthService() {
        this(new UtilisateurDAO());
    }

    public AuthService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    public Utilisateur inscrire(String prenom, String nom, String email, String motDePasse,
                                String telephone, String pays, String ville, boolean acceptTerms)
            throws AuthException {

        String cleanPrenom = trim(prenom);
        String cleanNom = trim(nom);
        String cleanEmail = trim(email).toLowerCase();
        String cleanTelephone = trim(telephone);
        String cleanPays = trim(pays);
        String cleanVille = trim(ville);

        if (cleanPrenom.length() < 2 || cleanNom.length() < 2) {
            throw new AuthException("Le prénom et le nom sont obligatoires (2 caractères minimum).");
        }
        if (cleanPrenom.length() > 100 || cleanNom.length() > 100) {
            throw new AuthException("Le prénom et le nom ne doivent pas dépasser 100 caractères.");
        }
        if (cleanEmail.isEmpty() || cleanEmail.length() > 190 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new AuthException("Veuillez saisir une adresse e-mail valide.");
        }
        if (motDePasse == null || motDePasse.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthException("Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caractères.");
        }
        if (!cleanTelephone.isEmpty() && !PHONE_PATTERN.matcher(cleanTelephone).matches()) {
            throw new AuthException("Veuillez saisir un numéro de téléphone valide.");
        }
        if (cleanPays.length() < 2 || cleanVille.length() < 2) {
            throw new AuthException("Le pays et la ville sont obligatoires.");
        }
        if (!acceptTerms) {
            throw new AuthException("Veuillez accepter les conditions d'utilisation et la politique de confidentialité.");
        }
        if (utilisateurDAO.existsByEmail(cleanEmail)) {
            throw new AuthException("Un compte existe déjà avec cette adresse e-mail.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(cleanPrenom);
        utilisateur.setNom(cleanNom);
        utilisateur.setEmail(cleanEmail);
        utilisateur.setMotDePasse(BCrypt.hashpw(motDePasse, BCrypt.gensalt(BCRYPT_ROUNDS)));
        utilisateur.setTelephone(cleanTelephone.isEmpty() ? null : cleanTelephone);
        utilisateur.setPays(cleanPays);
        utilisateur.setVille(cleanVille);
        utilisateur.setStatut(StatutUtilisateur.actif);

        return utilisateurDAO.save(utilisateur);
    }

    public Utilisateur connecter(String email, String motDePasse) throws AuthException {
        String cleanEmail = trim(email).toLowerCase();

        if (cleanEmail.isEmpty() || !EMAIL_PATTERN.matcher(cleanEmail).matches()
                || motDePasse == null || motDePasse.isEmpty()) {
            throw new AuthException("Veuillez saisir une adresse e-mail valide et votre mot de passe.");
        }

        Optional<Utilisateur> optUser = utilisateurDAO.findByEmail(cleanEmail);
        if (optUser.isEmpty()) {
            throw new AuthException("Adresse e-mail ou mot de passe incorrect.");
        }

        Utilisateur utilisateur = optUser.get();

        if (utilisateur.getStatut() == StatutUtilisateur.suspendu) {
            throw new AuthException("Votre compte est suspendu. Veuillez contacter l'administration.");
        }
        if (utilisateur.getStatut() == StatutUtilisateur.supprime) {
            throw new AuthException("Ce compte n'est plus actif.");
        }

        String storedHash = utilisateur.getMotDePasse();
        // Option stricte : refuse tout mot de passe qui n'est pas un hash BCrypt valide
        if (!isValidBcryptHash(storedHash) || !BCrypt.checkpw(motDePasse, storedHash)) {
            throw new AuthException("Adresse e-mail ou mot de passe incorrect.");
        }

        return utilisateur;
    }

    private static boolean isValidBcryptHash(String hash) {
        if (hash == null || hash.length() != 60) {
            return false;
        }
        return hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$");
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
