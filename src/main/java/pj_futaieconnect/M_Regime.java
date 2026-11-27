/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

public class M_Regime {

    private Db_mariadb db;
    private String codeRegime;
    private String libelle;

    // Constructeur avec tous les paramètres
    public M_Regime(Db_mariadb db, String codeRegime, String libelle) {
        this.db = db;
        this.codeRegime = codeRegime;
        this.libelle = libelle;
    }

    // Constructeur pour insertion
    public M_Regime(Db_mariadb db, String codeRegime, String libelle, boolean insert) throws SQLException {
        this.db = db;
        this.codeRegime = codeRegime;
        this.libelle = libelle;
        
        if (insert == true){
        db.executer("INSERT INTO FU_REGIME (codeRegime, libelle) VALUES (?, ?)", codeRegime, libelle);
        }
    }

    // Constructeur pour récupération par ID
    public M_Regime(Db_mariadb db, String codeRegime) throws SQLException {
        this.db = db;
        try (var requete = db.prepare("SELECT * FROM FU_REGIME WHERE codeRegime=?")) {
            requete.setString(1, codeRegime);
            try (var res = requete.executeQuery()) {
                if (res.next()) {
                    this.codeRegime = res.getString("codeRegime");
                    this.libelle = res.getString("libelle");
                }
            }
        }
    }

    // Mise à jour
    public void update() throws SQLException {
        db.executer("UPDATE FU_REGIME SET libelle=? WHERE codeRegime=?", libelle, codeRegime);
    }

    // Suppression
    public void delete() throws SQLException {
        db.executer("DELETE FROM FU_REGIME WHERE codeRegime=?", codeRegime);
    }

    // Getter et Setter
    public String getCodeRegime() {
        return codeRegime;
    }

    public void setCodeRegime(String codeRegime) {
        this.codeRegime = codeRegime;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    // Récupération de toutes les entrées
    public static LinkedHashMap<String, M_Regime> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<String, M_Regime> lesRegimes = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_REGIME ORDER BY codeRegime ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            String codeRegime = res.getString("codeRegime");
            String libelle = res.getString("libelle");

            M_Regime unRegime = new M_Regime(db, codeRegime, libelle);
            lesRegimes.put(codeRegime, unRegime);
        }
        return lesRegimes;
    }

    @Override
    public String toString() {
        return "M_Regime{" + "codeRegime='" + codeRegime + "', libelle='" + libelle + "'}";
    }

    // Main pour tester
    public static void main(String[] args) throws Exception {
        Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Regime unRegime;

        // Test ajout
//         unRegime = new M_Regime(maBase, "A", "demi_resident", true);
//         System.out.println(unRegime.toString());

        // Test récupération par code
//         unRegime = new M_Regime(maBase, "A");
//         System.out.println(unRegime.toString());

        // Modification
//         unRegime.setLibelle("Interne");
//         unRegime.update();
        // System.out.println("Régime modifié : " + new M_Regime(maBase, "R1"));

        // Suppression
//         unRegime.delete();
//        LinkedHashMap<String, M_Regime> lesRegimes;
//
//        lesRegimes = M_Regime.getRecords(maBase);
//        
//        //Parcourir le dictionnaire pour afficher son contenu
//        for (String uneCle : lesRegimes.keySet()) {
//            unRegime = lesRegimes.get(uneCle);
//            System.out.println(unRegime.toString());
//         }
    }
}
