/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

public class M_Chambre {

    private Db_mariadb db;
    private String codeChambre;
    private String descriptif;
    private int idEtage;
    private int idCategorie;

    // Constructeur complet
    public M_Chambre(Db_mariadb db, String codeChambre, String descriptif, int idEtage, int idCategorie) {
        this.db = db;
        this.codeChambre = codeChambre;
        this.descriptif = descriptif;
        this.idEtage = idEtage;
        this.idCategorie = idCategorie;
    }

    // Constructeur d'insertion
    public M_Chambre(Db_mariadb db, String codeChambre, String descriptif, int idEtage, int idCategorie, boolean insert) throws SQLException {
        this.db = db;
        this.codeChambre = codeChambre;
        this.descriptif = descriptif;
        this.idEtage = idEtage;
        this.idCategorie = idCategorie;

        if (insert = true) {
            db.executer("INSERT INTO FU_CHAMBRE (codeChambre, descriptif, idEtage, idCategorie) VALUES (?, ?, ?, ?)", codeChambre, descriptif, idEtage, idCategorie);
        }
    }

    // Constructeur de récupération par clé primaire
    public M_Chambre(Db_mariadb db, String codeChambre) throws SQLException {
        this.db = db;
        this.codeChambre = codeChambre;

        try (var requete = db.prepare("SELECT * FROM FU_CHAMBRE WHERE codeChambre=?")) {
            requete.setString(1, codeChambre);
            try (var res = requete.executeQuery()) {
                if (res.next()) {
                    this.descriptif = res.getString("descriptif");
                    this.idEtage = res.getInt("idEtage");
                    this.idCategorie = res.getInt("idCategorie");
                }
            }
        }
    }

    // UPDATE
    public void update() throws SQLException {
        db.executer("UPDATE FU_CHAMBRE SET descriptif=?, idEtage=?, idCategorie=? WHERE codeChambre=?", descriptif, idEtage, idCategorie, codeChambre);
    }

    // DELETE
    public void delete() throws SQLException {
        db.executer("DELETE FROM FU_CHAMBRE WHERE codeChambre=?", codeChambre);
    }

    // STATIC - Get all records
    public static LinkedHashMap<String, M_Chambre> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<String, M_Chambre> lesChambres = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_CHAMBRE ORDER BY codeChambre";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            String codeChambre = res.getString("codeChambre");
            String descriptif = res.getString("descriptif");
            int idEtage = res.getInt("idEtage");
            int idCategorie = res.getInt("idCategorie");

            M_Chambre uneChambre = new M_Chambre(db, codeChambre, descriptif, idEtage, idCategorie);
            lesChambres.put(codeChambre, uneChambre);
        }
        return lesChambres;
    }

    // GETTERS / SETTERS
    public String getCodeChambre() {
        return codeChambre;
    }

    public void setCodeChambre(String codeChambre) {
        this.codeChambre = codeChambre;
    }

    public String getDescriptif() {
        return descriptif;
    }

    public void setDescriptif(String descriptif) {
        this.descriptif = descriptif;
    }

    public int getIdEtage() {
        return idEtage;
    }

    public void setIdEtage(int idEtage) {
        this.idEtage = idEtage;
    }

    public int getIdCategorie() {
        return idCategorie;
    }

    public void setIdCategorie(int idCategorie) {
        this.idCategorie = idCategorie;
    }

    @Override
    public String toString() {
        return "M_Chambre{"
                + "codeChambre='" + codeChambre + ", descriptif='" + descriptif + ", idEtage=" + idEtage + ", idCategorie=" + idCategorie + '}';
    }

    // MAIN de test (facultatif)
    public static void main(String[] args) throws Exception {
        Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Chambre uneChambre;

        // Test insertion
//        uneChambre = new M_Chambre(maBase, "102", "test", 2, 1);
//        System.out.println(uneChambre);
        // 2eme construteur
//        uneChambre = new M_Chambre(maBase, "999", "test", 2, 1, true);
//        System.out.println(uneChambre);
        // 3 eme constructeur
        uneChambre = new M_Chambre(maBase, "999");
        System.out.println(uneChambre);
        // Test update
//        uneChambre.setDescriptif("Chambre rénovée avec balcon");
//        uneChambre.update();
        // Test delete
//        uneChambre.delete();
        // Test récupération
//        LinkedHashMap<String, M_Chambre> lesChambres = M_Chambre.getRecords(db);
//        for (String cle : lesChambres.keySet()) {
//            uneChambre = lesChambres.get(cle);
//            System.out.println(uneChambre);
//        }
    }
}
