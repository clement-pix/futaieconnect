/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;

/**
 *
 * @author mussetc
 */
public class M_Role {

    private Db_mariadb db;
    private int idRole;
    private String libelle;

    public M_Role(Db_mariadb db, int idRole, String libelle) {
        this.db = db;
        this.idRole = idRole;
        this.libelle = libelle;
    }

    public M_Role(Db_mariadb db, String libelle) throws SQLException {
        this.db = db;
        this.libelle = libelle;

        try (var requete = db.prepareInsert("INSERT INTO FU_ROLE (libelle) VALUES (?)")) {
            requete.setString(1, libelle);
            requete.executeUpdate();
            try (var cles = requete.getGeneratedKeys()) {
                if (!cles.next()) throw new SQLException("Identifiant du rôle indisponible.");
                this.idRole = cles.getInt(1);
            }
        }
    }

    public int getIdRole() {
        return idRole;
    }

    public Db_mariadb getDb() {
        return db;
    }

    public void setDb(Db_mariadb db) {
        this.db = db;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public M_Role(Db_mariadb db, int idRole) throws SQLException {
        this.db = db;
        this.idRole = idRole;
        String sql = "SELECT * FROM FU_ROLE WHERE idRole = " + idRole;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.libelle = res.getString("libelle");
        }
    }

    public void update() throws SQLException {
        try (var requete = db.prepare("UPDATE FU_ROLE SET libelle = ? WHERE idRole = ?")) {
            requete.setString(1, libelle);
            requete.setInt(2, idRole);
            requete.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_ROLE WHERE idRole = " + idRole + ";";
        db.sqlExec(sql);
    }

    public static LinkedHashMap<Integer, M_Role> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Role> lesRoles = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_ROLE ORDER BY idRole ASC";
        ResultSet res = db.sqlSelect(sql);

        while (res.next()) {
            int cle = res.getInt("idRole");
            String libelle = res.getString("libelle");

            M_Role unRole = new M_Role(db, cle, libelle);
            lesRoles.put(cle, unRole);
        }
        return lesRoles;
    }

    @Override
    public String toString() {
        return "M_Role{" + "idRole=" + idRole + ", libelle='" + libelle + '}';
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Role unRole;

        LinkedHashMap<Integer, M_Role> lesRoles;

        //Appel de getRecords
        lesRoles = M_Role.getRecords(maBase);

        //Parcourir le dictionnaire pour afficher son contenu
        for (Integer uneCle : lesRoles.keySet()) {
            unRole = lesRoles.get(uneCle);
            System.out.println(unRole.toString());
        }
    }
}
