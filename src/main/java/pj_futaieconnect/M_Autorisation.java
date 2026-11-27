/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/**
 *
 * @author mussetc
 */
public class M_Autorisation {

    private Db_mariadb db;
    private int id;
    private String code, description;
    
    
    
    public M_Autorisation(Db_mariadb db, int id, String code, String description) {
        this.db = db;
        this.id = id;        
        this.code = code;
        this.description = description;

    }
    
    public M_Autorisation(Db_mariadb db, String code, String description) throws SQLException{
        this.db = db;
        this.code = code;
        this.description = description;
        String sql = "INSERT INTO FU_AUTORISATION (code, description) VALUES (?, ?)";
        try (var requete = db.prepareInsert(sql)) {
            requete.setString(1, code);
            requete.setString(2, description);
            requete.executeUpdate();
            try (var cles = requete.getGeneratedKeys()) {
                if (!cles.next()) throw new SQLException("Identifiant d’autorisation indisponible.");
                this.id = cles.getInt(1);
            }
        }
    }
    
    public M_Autorisation(Db_mariadb db, int id) throws SQLException {
        this.db = db;
        this.id = id;
        String sql = "SELECT * FROM FU_AUTORISATION WHERE id = " + id;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.code = res.getString("code");
            this.description = res.getString("description");
        }
    }

    public void setDb(Db_mariadb db) {
        this.db = db;
    }

    public int getId() {
        return id;
    }

    public Db_mariadb getDb() {
        return db;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    
    public void update() throws SQLException {
        String sql = "UPDATE FU_AUTORISATION SET code = ?, description = ? WHERE id = ?";
        try (var requete = db.prepare(sql)) {
            requete.setString(1, code);
            requete.setString(2, description);
            requete.setInt(3, id);
            requete.executeUpdate();
        }
    }
    
    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_AUTORISATION WHERE id = " + id + ";";
        db.sqlExec(sql);
    }

    public static LinkedHashMap<Integer, M_Autorisation> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Autorisation> lesAutorisations = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_AUTORISATION ORDER BY id ASC";
        ResultSet res = db.sqlSelect(sql);
        
                while (res.next()) {
            int cle = res.getInt("id");
            String code = res.getString("code");
            String description = res.getString("description");

            M_Autorisation uneAutorisation = new M_Autorisation(db, cle, code, description);
            lesAutorisations.put(cle, uneAutorisation);
        }
        return lesAutorisations;
        
    }
    
    @Override
    public String toString() {
        return "M_Utilisateur{" + "id='" + id + "', code='" + code + "', description='" + description + "'}";
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Autorisation uneAutorisation;
        
        //1er constructeur
//        uneAutorisation = new M_Autorisation(maBase, 10, "musset", "clement");
//        System.out.println(uneAutorisation.toString());
        //2eme constructeur
//        uneAutorisation = new M_Autorisation(maBase, "test", "clementt");
//        System.out.println(uneAutorisation.toString());
        //3eme constructeur
//        uneAutorisation = new M_Autorisation(maBase, 13);
//        System.out.println(uneAutorisation.toString());  
        //tests getteurs/setteurs
//        uneAutorisation.setCode("muss");
//        System.out.println(uneAutorisation.getCode());
//
//        uneAutorisation.setDescription("tese");
//        System.out.println(uneAutorisation.getDescription());
//
        //test update
//        uneAutorisation.update();
        //test delete
//        uneAutorisation.delete();
//        LinkedHashMap<Integer, M_Autorisation> lesAutorisations;
//
//        //Appel de getRecords
//        lesAutorisations = M_Autorisation.getRecords(maBase);
//
//        //Parcourir le dictionnaire pour afficher son contenu
//        for (Integer uneCle : lesAutorisations.keySet()) {
//            uneAutorisation = lesAutorisations.get(uneCle);
//            System.out.println(uneAutorisation.toString());
//        }
    }
}
