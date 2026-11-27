/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

public class M_Prise {

    private Db_mariadb db;
    private int idPrise;
    private String codePrise;
    private String codeChambre;

    // Constructeur complet
    public M_Prise(Db_mariadb db, int idPrise, String codePrise, String codeChambre) {
        this.db = db;
        this.idPrise = idPrise;
        this.codePrise = codePrise;
        this.codeChambre = codeChambre;
    }

    // Constructeur pour insertion
    public M_Prise(Db_mariadb db, String codePrise, String codeChambre) throws SQLException {
        this.db = db;
        this.codePrise = codePrise;
        this.codeChambre = codeChambre;

        db.executer("INSERT INTO FU_PRISE (codePrise, codeChambre) VALUES (?, ?)", codePrise, codeChambre);

        ResultSet res = db.sqlLastId();
        if (res.first()) {
            this.idPrise = res.getInt("id");
        }
    }

    // Constructeur par ID
    public M_Prise(Db_mariadb db, int idPrise) throws SQLException {
        this.db = db;
        this.idPrise = idPrise;
        String sql = "SELECT * FROM FU_PRISE WHERE idPrise = " + idPrise;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.codePrise = res.getString("codePrise");
            this.codeChambre = res.getString("codeChambre");
        }
    }

    // Méthode de mise à jour
    public void update() throws SQLException {
        db.executer("UPDATE FU_PRISE SET codePrise=?, codeChambre=? WHERE idPrise=?", codePrise, codeChambre, idPrise);
    }

    // Méthode de suppression
    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_PRISE WHERE idPrise = " + idPrise + ";";
        db.sqlExec(sql);
    }

    // Méthode de récupération globale
    public static LinkedHashMap<Integer, M_Prise> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Prise> lesPrises = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_PRISE ORDER BY idPrise ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            int cle = res.getInt("idPrise");
            String codePrise = res.getString("codePrise");
            String codeChambre = res.getString("codeChambre");

            M_Prise unePrise = new M_Prise(db, cle, codePrise, codeChambre);
            lesPrises.put(cle, unePrise);
        }
        return lesPrises;
    }

    // Getters / Setters
    public int getIdPrise() {
        return idPrise;
    }

    public String getCodePrise() {
        return codePrise;
    }

    public void setCodePrise(String codePrise) {
        this.codePrise = codePrise;
    }

    public String getCodeChambre() {
        return codeChambre;
    }

    public void setCodeChambre(String codeChambre) {
        this.codeChambre = codeChambre;
    }

    @Override
    public String toString() {
        return "M_Prise{"+"idPrise=" + idPrise + ", codePrise='" + codePrise + ", codeChambre='" + codeChambre + '}';
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Prise unePrise;

        // Test insertion
//        unePrise = new M_Prise(maBase, "P01", "102");
//        System.out.println(unePrise);
        // Test récupération par ID
//        unePrise = new M_Prise(maBase, 90);
//        System.out.println(unePrise);
        // Test update
//        unePrise.setCodeChambre("103");
//        unePrise.update();
        // Test suppression
//        unePrise.delete();
        // Test getRecords
        
        LinkedHashMap<Integer, M_Prise> lesPrises;

        lesPrises = M_Prise.getRecords(maBase);

        //Parcourir le dictionnaire pour afficher son contenu
        for (Integer uneCle : lesPrises.keySet()) {
            unePrise = lesPrises.get(uneCle);
            System.out.println(unePrise.toString());
        }
    }
}
