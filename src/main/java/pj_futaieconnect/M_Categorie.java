/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pj_futaieconnect;

import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.LinkedHashMap;

/**
 * Modèle de gestion des catégories de chambres.
 * Version d'origine écrite par Alice Clochard, enseignante en BTS SIO,
 * et fournie en cours comme exemple de gestion des données d'un modèle.
 * Cette version a été adaptée pour FutaieConnect.
 *
 * @author Alice Clochard (clocharda)
 */
public class M_Categorie {

    private Db_mariadb db;
    private int idCategorie;
    private int capaciteMax;
    private float prix;
    private String descriptif;

    public M_Categorie(Db_mariadb db, int idCategorie, int capaciteMax, float prix, String descriptif) {
        this.db = db;
        this.idCategorie = idCategorie;
        this.capaciteMax = capaciteMax;
        this.prix = prix;
        this.descriptif = descriptif;
    }

    public M_Categorie(Db_mariadb db, int capaciteMax, float prix, String descriptif) throws SQLException {
        this.db = db;
        this.capaciteMax = capaciteMax;
        this.prix = prix;
        this.descriptif = descriptif;
        String sql = "INSERT INTO FU_CATEGORIE (capaciteMax, prix, descriptif) VALUES (?, ?, ?)";
        try (var requete = db.prepareInsert(sql)) {
            requete.setInt(1, capaciteMax);
            requete.setFloat(2, prix);
            requete.setString(3, descriptif);
            requete.executeUpdate();
            try (var cles = requete.getGeneratedKeys()) {
                if (!cles.next()) throw new SQLException("Identifiant de catégorie indisponible.");
                this.idCategorie = cles.getInt(1);
            }
        }
    }

    public M_Categorie(Db_mariadb db, int idCategorie) throws SQLException {
        this.db = db;
        this.idCategorie = idCategorie;
        String sql;
        sql = "SELECT * FROM FU_CATEGORIE WHERE idCategorie = " + idCategorie;
        ResultSet res;
        res = db.sqlSelect(sql);
        res.first();
        this.capaciteMax = res.getInt("capaciteMax");
        this.prix = res.getFloat("prix");
        this.descriptif = res.getString("descriptif");
    }

    public int getIdCategorie() {
        return idCategorie;
    }

    public Db_mariadb getDb() {
        return db;
    }

    public void setDb(Db_mariadb db) {
        this.db = db;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public float getPrix() {
        return prix;
    }

    public void setPrix(float prix) {
        this.prix = prix;
    }

    public String getDescriptif() {
        return descriptif;
    }

    public void setDescriptif(String descriptif) {
        this.descriptif = descriptif;
    }

    public void update() throws SQLException {
        String sql = "UPDATE FU_CATEGORIE SET capaciteMax = ?, prix = ?, descriptif = ? WHERE idCategorie = ?";
        try (var requete = db.prepare(sql)) {
            requete.setInt(1, capaciteMax);
            requete.setFloat(2, prix);
            requete.setString(3, descriptif);
            requete.setInt(4, idCategorie);
            requete.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        String sql;
        sql = "DELETE FROM FU_CATEGORIE WHERE idCategorie = " + idCategorie + ";";
        db.sqlExec(sql);
    }

    public static LinkedHashMap<Integer, M_Categorie> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Categorie> lesCategs;
        lesCategs = new LinkedHashMap();
        M_Categorie uneCateg;

        int cle, capaciteMax;
        float prix;
        String descriptif;

        String sql;
        sql = "SELECT * FROM FU_CATEGORIE ORDER BY descriptif";
        ResultSet res;
        res = db.sqlSelect(sql);

        while (res.next()) {
            cle = res.getInt("idCategorie");
            descriptif = res.getString("descriptif");
            capaciteMax = res.getInt("capaciteMax");
            prix = res.getFloat("prix");

            uneCateg = new M_Categorie(db, cle, capaciteMax, prix, descriptif);
            lesCategs.put(cle, uneCateg);
        }
        // System.out.println("fin get records");
        return lesCategs;
    }

    @Override
    public String toString() {
        return "M_Categorie{" + "idCategorie=" + idCategorie + ", capaciteMax=" + capaciteMax + ", prix=" + prix + ", descriptif=" + descriptif + '}';
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Categorie uneCateg;

        //1er constructeur
//        uneCateg = new M_Categorie(maBase, 123, 4, 12.25f, "Grande chambre");
//        System.out.println(uneCateg.toString());
        //2eme constructeur
//        uneCateg = new M_Categorie(maBase, 3, 23.50f, "Chambre");
//        System.out.println(uneCateg.toString());
        //3eme constructeur
//        uneCateg = new M_Categorie(maBase, 12);
//        System.out.println(uneCateg.toString());  
//        tests getteurs/setteurs
//        uneCateg.setCapaciteMax(3);
//        System.out.println(uneCateg.getCapaciteMax());
//
//        uneCateg.setPrix(12.50f);
//        System.out.println(uneCateg.getPrix());
//
//        uneCateg.setDescriptif("autre chambre");
//        System.out.println(uneCateg.getDescriptif());
        //test update
//        uneCateg.update();
        //test delete
//        uneCateg.delete();
        //test de getRecords
        LinkedHashMap<Integer, M_Categorie> lesCategories;

        //Appel de getRecords
        lesCategories = M_Categorie.getRecords(maBase);
        lesCategories.values().removeIf(categorie -> categorie.getCapaciteMax() != 1);

        //Parcourir le dictionnaire pour afficher son contenu
        for (Integer uneCle : lesCategories.keySet()) {
            uneCateg = lesCategories.get(uneCle);
            System.out.println(uneCateg.toString());
        }

    }
}
