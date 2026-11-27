/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/** Représente une classe identifiée par son code et son année scolaire. */
public class M_Classe {

    private Db_mariadb db;
    private String codeClasse;
    private String libelle;
    private String codeAs;
    private Integer capaciteMax;
    private int effectif;

    static class ClasseInvalide extends SQLException {
        ClasseInvalide(String message) { super(message); }
    }

    public Integer getCapaciteMax() { return capaciteMax; }
    public int getEffectif() { return effectif; }

    /** Vérifie la limite dans une transaction. En modification, l’étudiant concerné n’est pas recompté. */
    static void verifierPlace(Db_mariadb db, String code, String annee, int etudiantExclu) throws SQLException {
        M_Classe classe = lirePourModification(db, code, annee, etudiantExclu);
        if (classe.capaciteMax != null && classe.effectif >= classe.capaciteMax) {
            throw new ClasseInvalide("Cette classe a atteint son effectif maximal (" + classe.capaciteMax + ").");
        }
    }

    private static M_Classe lirePourModification(Db_mariadb db, String code, String annee, int etudiantExclu) throws SQLException {
        var classe = new M_Classe(db, code, "", annee);
        try (var requete = db.prepare("SELECT libelle, capaciteMax FROM FU_CLASSE WHERE codeClasse=? AND codeAs=? FOR UPDATE")) {
            requete.setString(1, code);
            requete.setString(2, annee);
            try (var resultat = requete.executeQuery()) {
                if (!resultat.next()) throw new ClasseInvalide("Classe introuvable pour cette année scolaire.");
                classe.libelle = resultat.getString(1);
                classe.capaciteMax = resultat.getObject(2, Integer.class);
            }
        }
        try (var requete = db.prepare("""
                SELECT idEtudiant FROM FU_ETUDIANT WHERE codeClasse=? AND codeAs=?
                AND idEtudiant<>? FOR UPDATE
                """)) {
            requete.setString(1, code);
            requete.setString(2, annee);
            requete.setInt(3, etudiantExclu);
            try (var resultat = requete.executeQuery()) {
                while (resultat.next()) classe.effectif++;
            }
        }
        return classe;
    }

    /** Modifie le libellé et la limite sans changer les identifiants utilisés par les étudiants. */
    static void modifierParametres(Db_mariadb db, String code, String annee, String libelle, Integer limite) throws SQLException {
        if (libelle == null || libelle.isBlank() || libelle.strip().length() > 100) {
            throw new ClasseInvalide("Saisis un nom de classe de 1 à 100 caractères.");
        }
        if (limite != null && limite < 1) throw new ClasseInvalide("La limite doit être supérieure à zéro.");
        db.inTransaction(() -> {
            var classe = lirePourModification(db, code, annee, 0);
            if (limite != null && limite < classe.effectif) {
                throw new ClasseInvalide("La limite ne peut pas être inférieure aux " + classe.effectif + " étudiants déjà inscrits.");
            }
            try (var requete = db.prepare("UPDATE FU_CLASSE SET libelle=?, capaciteMax=? WHERE codeClasse=? AND codeAs=?")) {
                requete.setString(1, libelle.strip());
                if (limite == null) requete.setNull(2, java.sql.Types.INTEGER);
                else requete.setInt(2, limite);
                requete.setString(3, code);
                requete.setString(4, annee);
                requete.executeUpdate();
            }
        });
    }

    static java.util.List<M_Classe> listeAvecEffectifs(Db_mariadb db) throws SQLException {
        var classes = new java.util.ArrayList<M_Classe>();
        try (var requete = db.prepare("""
                SELECT c.codeClasse,c.codeAs,c.libelle,c.capaciteMax,COUNT(e.idEtudiant) AS effectif
                FROM FU_CLASSE c LEFT JOIN FU_ETUDIANT e ON e.codeClasse=c.codeClasse AND e.codeAs=c.codeAs
                GROUP BY c.codeClasse,c.codeAs,c.libelle,c.capaciteMax ORDER BY c.codeAs DESC,c.codeClasse
                """); var resultat = requete.executeQuery()) {
            while (resultat.next()) {
                var classe = new M_Classe(db, resultat.getString(1), resultat.getString(3), resultat.getString(2));
                classe.capaciteMax = resultat.getObject(4, Integer.class);
                classe.effectif = resultat.getInt(5);
                classes.add(classe);
            }
        }
        return classes;
    }

    public M_Classe(Db_mariadb db, String codeClasse, String libelle, String codeAs) {
        this.db = db;
        this.codeClasse = codeClasse;
        this.libelle = libelle;
        this.codeAs = codeAs;
    }

    public M_Classe(Db_mariadb db, String codeClasse, String libelle, String codeAs, boolean insert) throws SQLException {
        this.db = db;
        this.codeClasse = codeClasse;
        this.libelle = libelle;
        this.codeAs = codeAs;
        
        if (insert == true) {
        db.executer("INSERT INTO FU_CLASSE (codeClasse, libelle, codeAs) VALUES (?, ?, ?)", codeClasse, libelle, codeAs);
        }
    }

    public M_Classe(Db_mariadb db, String codeClasse) throws SQLException {
        this.db = db;
        try (var requete = db.prepare("SELECT * FROM FU_CLASSE WHERE codeClasse=? ORDER BY codeAs DESC LIMIT 1")) {
            requete.setString(1, codeClasse);
            try (var res = requete.executeQuery()) {
                if (res.next()) {
                    this.codeClasse = res.getString("codeClasse");
                    this.libelle = res.getString("libelle");
                    this.codeAs = res.getString("codeAs");
                }
            }
        }
    }

    public void update() throws SQLException {
        db.executer("UPDATE FU_CLASSE SET libelle=? WHERE codeClasse=? AND codeAs=?", libelle, codeClasse, codeAs);
    }

    public void delete() throws SQLException {
        db.executer("DELETE FROM FU_CLASSE WHERE codeClasse=? AND codeAs=?", codeClasse, codeAs);
    }

    public String getCodeClasse() {
        return codeClasse;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCodeAs() {
        return codeAs;
    }

    public Db_mariadb getDb() {
        return db;
    }

    public void setDb(Db_mariadb db) {
        this.db = db;
    }

    public void setCodeClasse(String codeClasse) {
        this.codeClasse = codeClasse;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public void setCodeAs(String codeAs) {
        this.codeAs = codeAs;
    }
    
    public static LinkedHashMap<String, M_Classe> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<String, M_Classe> lesClasses = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_CLASSE ORDER BY codeClasse ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            String codeClasse = res.getString("codeClasse");
            String libelle = res.getString("libelle");
            String codeAs = res.getString("codeAs");
            
            M_Classe uneClasse = new M_Classe(db, codeClasse, libelle, codeAs);
            lesClasses.put(codeClasse, uneClasse);
        }
        return lesClasses;
    }

    @Override
    public String toString() {
        return "M_Classe{" + "codeClasse='" + codeClasse + "', libelle='" + libelle + "', codeAs='" + codeAs + "'}";
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Classe uneClasse;

        // 1er constructeur
//        uneClasse = new M_Classe(maBase, "SIO22", "Classe Informatique", "23-24");
//        System.out.println(uneClasse.toString());
        
        
        // 2eme constructeur
//        uneClasse = new M_Classe(maBase, "SIO22", "Classe Informatique", "23-24", true);
//        System.out.println(uneClasse.toString());

//         3ème constructeur
//         uneClasse = new M_Classe(maBase, "SIO22");
//         System.out.println(uneClasse.toString());
//
//         Modification des informations de la classe
//         uneClasse.setLibelle("classe Réseaux");
//         System.out.println(uneClasse.getLibelle());
//         uneClasse.update();

        // Suppression d'une classe
//         uneClasse.delete();
//         System.out.println("Classe supprimée.");
//        LinkedHashMap<String, M_Classe> lesClasses;
//        lesClasses = M_Classe.getRecords(maBase);

//         Récupérer toutes les classes et les afficher
//        for (String uneCle : lesClasses.keySet()) {
//            uneClasse = lesClasses.get(uneCle);
//            System.out.println(uneClasse.toString());
//         }
    }
}
