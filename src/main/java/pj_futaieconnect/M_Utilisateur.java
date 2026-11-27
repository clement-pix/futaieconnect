package pj_futaieconnect;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;

/** Gère les comptes : état actif, vérification BCrypt et enregistrement des informations. */
public class M_Utilisateur {

    private Db_mariadb db;
    private int idUtilisateur;
    private int idRole;
    private boolean actif;
    private String nom, prenom, login, mp, telephone, mail;
    private LocalDateTime datedermodifmp;

    /** Retourne le compte actif si les identifiants sont valides, sinon retourne null. */
    public static M_Utilisateur connection_log(Db_mariadb db, String login, String motpasse) throws SQLException {
        if (login == null || motpasse == null) {
            return null;
        }
        try (var statement = db.prepare("SELECT * FROM FU_UTILISATEUR WHERE login = ? AND actif = TRUE")) {
            statement.setString(1, login);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !motPasseCorrect(motpasse, result.getString("mp"))) {
                    return null;
                }
                return lireUtilisateur(db, result);
            }
        }
    }

    private static boolean motPasseCorrect(String password, String hash) {
        if (password == null || hash == null) return false;
        try {
            return BCrypt.verifyer().verify(password.toCharArray(), hash).verified;
        } catch (IllegalArgumentException invalidHash) {
            // Les anciens comptes non hachés doivent réinitialiser leur mot de passe.
            return false;
        }
    }

    private static M_Utilisateur lireUtilisateur(Db_mariadb db, ResultSet row) throws SQLException {
        return new M_Utilisateur(db, row.getInt("idUtilisateur"), row.getString("nom"),
                row.getString("prenom"), row.getString("login"), row.getString("mp"),
                row.getTimestamp("datedermodifmp").toLocalDateTime(), row.getString("telephone"),
                row.getString("mail"), row.getBoolean("actif"), row.getInt("idRole"));
    }

    public M_Utilisateur(Db_mariadb db, int idUtilisateur, String nom, String prenom, String login, String mp, LocalDateTime datedermodifmp, String telephone, String mail, boolean actif, int idRole) {
        this.db = db;
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.mp = mp;
        this.datedermodifmp = datedermodifmp;
        this.telephone = telephone;
        this.mail = mail;
        this.actif = actif;
        this.idRole = idRole;
    }

    public M_Utilisateur(Db_mariadb db, String nom, String prenom, String login, String mp, String telephone, String mail, boolean actif, int idRole) throws SQLException {
        this.db = db;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.mp = BCrypt.withDefaults().hashToString(12, mp.toCharArray());
        this.datedermodifmp = LocalDateTime.now();
        this.telephone = telephone;
        this.mail = mail;
        this.actif = actif;
        this.idRole = idRole;

        String sql = "INSERT INTO FU_UTILISATEUR (nom, prenom, login, mp, datedermodifmp, telephone, mail, actif, idRole) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (var statement = db.prepareInsert(sql)) {
            renseignerCompte(statement);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Compte créé sans identifiant retourné.");
                this.idUtilisateur = keys.getInt(1);
            }
        }
    }

    private void renseignerCompte(java.sql.PreparedStatement statement) throws SQLException {
        statement.setString(1, nom);
        statement.setString(2, prenom);
        statement.setString(3, login);
        statement.setString(4, mp);
        statement.setTimestamp(5, java.sql.Timestamp.valueOf(datedermodifmp));
        statement.setString(6, telephone);
        statement.setString(7, mail);
        statement.setBoolean(8, actif);
        statement.setInt(9, idRole);
    }

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public int getIdRole() {
        return idRole;
    }

    public void setIdRole(int idRole) {
        this.idRole = idRole;
    }

    public Db_mariadb getDb() {
        return db;
    }

    public void setDb(Db_mariadb db) {
        this.db = db;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMp() {
        return mp;
    }

    public boolean setMp(String ancien, String nouveau) {
        boolean modif;
        if (motPasseCorrect(ancien, mp)) {
            this.mp = BCrypt.withDefaults().hashToString(12, nouveau.toCharArray());
            setDatedermodifmp(LocalDateTime.now());
            modif = true;
        } else {
            modif = false;
        }

        return modif;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public LocalDateTime getDatedermodifmp() {
        return datedermodifmp;
    }

    public void setDatedermodifmp(LocalDateTime datedermodifmp) {
        this.datedermodifmp = datedermodifmp;
    }

    public M_Utilisateur(Db_mariadb db, int idUtilisateur) throws SQLException {
        this.db = db;
        this.idUtilisateur = idUtilisateur;
        try (var statement = db.prepare("SELECT * FROM FU_UTILISATEUR WHERE idUtilisateur = ?")) {
            statement.setInt(1, idUtilisateur);
            try (ResultSet res = statement.executeQuery()) {
                if (!res.next()) return;
            this.nom = res.getString("nom");
            this.prenom = res.getString("prenom");
            this.login = res.getString("login");
            this.mp = res.getString("mp");
            this.datedermodifmp = res.getTimestamp("datedermodifmp").toLocalDateTime();
            this.telephone = res.getString("telephone");
            this.mail = res.getString("mail");
            this.actif = res.getBoolean("actif");
            this.idRole = res.getInt("idRole");
            }
        }
    }

    public void update() throws SQLException {
        try (var statement = db.prepare("UPDATE FU_UTILISATEUR SET nom=?, prenom=?, login=?, mp=?, datedermodifmp=?, telephone=?, mail=?, actif=?, idRole=? WHERE idUtilisateur=?")) {
            renseignerCompte(statement);
            statement.setInt(10, idUtilisateur);
            statement.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        try (var statement = db.prepare("DELETE FROM FU_UTILISATEUR WHERE idUtilisateur = ?")) {
            statement.setInt(1, idUtilisateur);
            statement.executeUpdate();
        }
    }

    void updateProfile() throws SQLException {
        try (var statement = db.prepare("UPDATE FU_UTILISATEUR SET nom=?, prenom=?, login=?, telephone=? WHERE idUtilisateur=? AND actif=TRUE")) {
            statement.setString(1, nom);
            statement.setString(2, prenom);
            statement.setString(3, login);
            statement.setString(4, telephone);
            statement.setInt(5, idUtilisateur);
            statement.executeUpdate();
        }
    }

    void updatePassword() throws SQLException {
        try (var statement = db.prepare("UPDATE FU_UTILISATEUR SET mp=?, datedermodifmp=? WHERE idUtilisateur=? AND actif=TRUE")) {
            statement.setString(1, mp);
            statement.setTimestamp(2, java.sql.Timestamp.valueOf(datedermodifmp));
            statement.setInt(3, idUtilisateur);
            statement.executeUpdate();
        }
    }

    public static LinkedHashMap<Integer, M_Utilisateur> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Utilisateur> lesUtilisateurs = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_UTILISATEUR ORDER BY idUtilisateur ASC";
        ResultSet res = db.sqlSelect(sql);

        while (res.next()) {
            int cle = res.getInt("idUtilisateur");
            String nom = res.getString("nom");
            String prenom = res.getString("prenom");
            String login = res.getString("login");
            String mp = res.getString("mp");
            LocalDateTime datedermodifmp = res.getTimestamp("datedermodifmp").toLocalDateTime();
            String telephone = res.getString("telephone");
            String mail = res.getString("mail");
            boolean actif = res.getBoolean("actif");
            int idRole = res.getInt("idRole");

            M_Utilisateur unUtil = new M_Utilisateur(db, cle, nom, prenom, login, mp, datedermodifmp, telephone, mail, actif, idRole);
            lesUtilisateurs.put(cle, unUtil);
        }
        return lesUtilisateurs;
    }

    @Override
    public String toString() {
        return "M_Utilisateur{idUtilisateur=" + idUtilisateur + ", actif=" + actif + ", idRole=" + idRole + '}';
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Utilisateur unUtilisateur;

        //1er constructeur
//        unUtilisateur = new M_Utilisateur(maBase, 6,"musset", "clement", "mussetc", "test123", "0649811419", "mussetc@saintjo.org", 1, 1);
//        System.out.println(unUtilisateur.toString());
        //2eme constructeur
//        unUtilisateur = new M_Utilisateur(maBase, "musset", "clementt", "mussetc", "test123", "0649811419", "mussetc@saintjo.org", 1, 1);
//        System.out.println(unUtilisateur.toString());
        //3eme constructeur
//        unUtilisateur = new M_Utilisateur(maBase, 12);
//        System.out.println(unUtilisateur.toString());  
        //tests getteurs/setteurs
//        unUtilisateur.setNom("muss");
//        System.out.println(unUtilisateur.getNom());
//
//        unUtilisateur.setPrenom("clem");
//        System.out.println(unUilisateur.getPrenom());
//
//        unUtilisateur.setTelephone("0606811419");
//        System.out.println(uneUtilisateur.getTelephone());
        //test update
//        unUtilisateur.update();
        //test delete
//        unUtilisateur.delete();
//        

LinkedHashMap<Integer, M_Utilisateur> lesUtilisateurs;
//
//        //Appel de getRecords
//        lesUtilisateurs = M_Utilisateur.getRecords(maBase);
//
//        //Parcourir le dictionnaire pour afficher son contenu
//        for (Integer uneCle : lesUtilisateurs.keySet()) {
//            unUtilisateur = lesUtilisateurs.get(uneCle);
//            System.out.println(unUtilisateur.toString());
//        }
//        M_Utilisateur unUtil = M_Utilisateur.connection_log(maBase, "clocharda", "t");
//
//        if (unUtil == null) {
//            System.out.println("Erreur de connexion");
//        } else {
//            System.out.println(unUtil.toString());
//        }
    }
}
