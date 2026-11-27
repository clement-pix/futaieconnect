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
/** Représente la liaison entre un rôle et les autorisations qui lui sont attribuées. */
public class M_Autoriser {

    private Db_mariadb db;
    private int idAutorisation;
    private int idRole;
    private int id;

    public M_Autoriser(Db_mariadb db, int idAutorisation, int idRole, boolean insert) throws SQLException {
        this.db = db;
        this.idAutorisation = idAutorisation;
        this.idRole = idRole;

        if (insert) {
            try (var requete = db.prepare("INSERT INTO FU_AUTORISER (id, idRole) VALUES (?, ?)")) {
                requete.setInt(1, idAutorisation);
                requete.setInt(2, idRole);
                requete.executeUpdate();
            }
        }
    }

    public static LinkedHashMap<Integer, M_Autorisation> getlesAutorisations(Db_mariadb db, int idRole) throws SQLException {

        LinkedHashMap<Integer, M_Autorisation> lesAutorisations;
        lesAutorisations = new LinkedHashMap();
        M_Autorisation uneAutorisation;

        String sql = "SELECT * FROM FU_AUTORISATION  A "
                + "INNER JOIN FU_AUTORISER AU ON AU.id = A.id "
                + "WHERE IDROLE = " + idRole + ";";
        ResultSet res;
        res = db.sqlSelect(sql);

        while (res.next()) {
            int cle = res.getInt("ID");
            String code = res.getString("CODE");
            String description = res.getString("DESCRIPTION");
            uneAutorisation = new M_Autorisation(db, cle, code, description);
            lesAutorisations.put(cle, uneAutorisation);
        }

        return lesAutorisations;
    }

        @Override
    public String toString() {
        return "M_Utilisateur{" + "IDROLE='" + idRole + "', id='" + id + "'}";
    }
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Autorisation uneAuto;
        LinkedHashMap<Integer, M_Autorisation> lesAutos;
                
        
//        uneAuto = new M_Autoriser(maBase, 3, 7, true);
//        System.out.println(uneAuto.toString());
        
        lesAutos = M_Autoriser.getlesAutorisations(maBase, 1);
        for (Integer uneCle : lesAutos.keySet()){
            uneAuto = lesAutos.get(uneCle);
            System.out.println(uneAuto.toString());
        }
    }

}
