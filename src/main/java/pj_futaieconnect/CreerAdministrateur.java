package pj_futaieconnect;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Initialise le premier compte, sans mot de passe par défaut. */
final class CreerAdministrateur {
    private CreerAdministrateur() {}

    static void lancer() throws Exception {
        Console console = System.console();
        if (console == null) {
            throw new IllegalStateException("Lancez cette commande dans un terminal interactif.");
        }
        String login = console.readLine("Identifiant du premier administrateur : ");
        char[] motDePasse = console.readPassword("Mot de passe (12 caractères minimum) : ");
        try {
            creer(login, motDePasse);
            console.printf("Compte administrateur créé.%n");
        } finally {
            if (motDePasse != null) Arrays.fill(motDePasse, '\0');
        }
    }

    /** Enregistre le premier compte, uniquement si la base n’en contient aucun. */
    static void creer(String login, char[] motDePasse) throws Exception {
        if (login == null || !login.matches("[a-zA-Z0-9._-]{3,80}")) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }
        if (motDePasse == null || motDePasse.length < 12
                || StandardCharsets.UTF_8.encode(java.nio.CharBuffer.wrap(motDePasse)).remaining() > 72) {
            throw new IllegalArgumentException("Le mot de passe doit avoir au moins 12 caractères et au plus 72 octets UTF-8.");
        }
        String hash = BCrypt.withDefaults().hashToString(12, motDePasse);
        try (var connexion = java.sql.DriverManager.getConnection(
                "jdbc:mariadb:" + C_FutaieConnect.configuration("FUTAIE_DB"),
                C_FutaieConnect.configuration("FUTAIE_USER"),
                C_FutaieConnect.configuration("FUTAIE_PASSWORD"))) {
            String sql = "INSERT INTO FU_UTILISATEUR "
                    + "(nom, prenom, login, mp, datedermodifmp, actif, idRole) "
                    + "SELECT 'Administration', '', ?, ?, CURRENT_TIMESTAMP, TRUE, idRole "
                    + "FROM FU_ROLE WHERE idRole = 1 AND NOT EXISTS (SELECT 1 FROM FU_UTILISATEUR)";
            try (var requete = connexion.prepareStatement(sql)) {
                requete.setString(1, login);
                requete.setString(2, hash);
                if (requete.executeUpdate() != 1) {
                    throw new IllegalStateException("La base doit contenir le rôle administrateur et aucun compte.");
                }
            }
        }
    }
}
