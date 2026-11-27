/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pj_futaieconnect;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.TreeMap;

/** Représente une réservation et contrôle la capacité de la chambre sur les dates demandées. */
public class M_Location {

    private Db_mariadb db;
    private int idLocation, idEtudiant;
    private String codeChambre, codeAs;
    private LocalDate dateDebut, dateFin;

    public M_Location(Db_mariadb db, int idLocation, LocalDate dateDebut, LocalDate dateFin, String codeChambre, String codeAs, int idEtudiant) {
        this.db = db;
        this.idLocation = idLocation;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.codeChambre = codeChambre;
        this.codeAs = codeAs;
        this.idEtudiant = idEtudiant;
    }

    public M_Location(Db_mariadb db, LocalDate dateDebut, LocalDate dateFin, String codeChambre, String codeAs, int idEtudiant) throws SQLException {
        this.db = db;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.codeChambre = codeChambre;
        this.codeAs = codeAs;
        this.idEtudiant = idEtudiant;

        enregistrerLocation();
    }

    public M_Location(Db_mariadb db, int idLocation) throws SQLException {
        this.db = db;
        this.idLocation = idLocation;
        String sql = "SELECT * FROM FU_LOCATION WHERE idLocation = " + idLocation;
        ResultSet res = db.sqlSelect(sql);
        if (res.first()) {
            this.dateDebut = res.getDate("dateDebut").toLocalDate();
            this.dateFin = res.getDate("dateFin").toLocalDate();
            this.codeChambre = res.getString("codeChambre");
            this.codeAs = res.getString("codeAs");
            this.idEtudiant = res.getInt("idEtudiant");
        }
    }

    public void update() throws SQLException {
        if (idLocation <= 0) throw new SQLException("Location introuvable.");
        enregistrerLocation();
    }

    static class InvalidBooking extends SQLException {
        InvalidBooking(String message) { super(message); }
    }

    private void enregistrerLocation() throws SQLException {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new InvalidBooking("La date de fin doit être égale ou postérieure à la date de début.");
        }
        db.inTransaction(() -> {
            // Lock the room while checking availability and saving the booking.
            if (placesDisponibles(db, codeChambre, dateDebut, dateFin, idLocation, true) == 0) {
                throw new InvalidBooking("Cette chambre est complète pendant la période demandée.");
            }
            try (var year = db.prepare("SELECT codeAs FROM FU_ANNEE_SCOLAIRE WHERE dateDebut <= ? AND dateFin >= ? ORDER BY dateDebut DESC LIMIT 1")) {
                year.setDate(1, java.sql.Date.valueOf(dateDebut));
                year.setDate(2, java.sql.Date.valueOf(dateFin));
                try (var result = year.executeQuery()) {
                    if (!result.next()) throw new InvalidBooking("La période doit être comprise dans une année scolaire configurée.");
                    codeAs = result.getString(1);
                }
            }
            if (idLocation == 0) {
                try (var insert = db.prepareInsert("INSERT INTO FU_LOCATION (dateDebut, dateFin, codeChambre, codeAs, idEtudiant) VALUES (?, ?, ?, ?, ?)")) {
                    renseignerLocation(insert, 1);
                    insert.executeUpdate();
                    try (var keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Identifiant de location non retourné.");
                        idLocation = keys.getInt(1);
                    }
                }
            } else {
                try (var update = db.prepare("UPDATE FU_LOCATION SET idPrise = CASE WHEN codeChambre <> ? THEN NULL ELSE idPrise END, dateDebut=?, dateFin=?, codeChambre=?, codeAs=?, idEtudiant=? WHERE idLocation=?")) {
                    update.setString(1, codeChambre);
                    renseignerLocation(update, 2);
                    update.setInt(7, idLocation);
                    update.executeUpdate();
                }
            }
        });
    }

    /** Calcule les places libres sur toute la période, d’après le pic d’occupation. */
    static int placesDisponibles(Db_mariadb db, String roomCode, LocalDate dateDebut, LocalDate dateFin,
                               int excludedId, boolean lock) throws SQLException {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new InvalidBooking("La période n’est pas valide.");
        }
        String lockClause = lock ? " FOR UPDATE" : "";
        int capacity;
        try (var room = db.prepare("SELECT ca.capaciteMax FROM FU_CHAMBRE ch JOIN FU_CATEGORIE ca ON ca.idCategorie = ch.idCategorie WHERE ch.codeChambre = ?" + lockClause)) {
            room.setString(1, roomCode);
            try (var result = room.executeQuery()) {
                if (!result.next()) throw new InvalidBooking("Cette chambre n’existe pas.");
                capacity = result.getInt(1);
            }
        }

        var events = new TreeMap<LocalDate, Integer>();
        try (var bookings = db.prepare("SELECT dateDebut, dateFin FROM FU_LOCATION WHERE codeChambre = ? AND idLocation <> ? AND dateDebut <= ? AND dateFin >= ?" + lockClause)) {
            bookings.setString(1, roomCode);
            bookings.setInt(2, excludedId);
            bookings.setDate(3, java.sql.Date.valueOf(dateFin));
            bookings.setDate(4, java.sql.Date.valueOf(dateDebut));
            try (var results = bookings.executeQuery()) {
                while (results.next()) {
                    LocalDate from = results.getDate(1).toLocalDate();
                    LocalDate to = results.getDate(2).toLocalDate();
                    events.merge(from.isBefore(dateDebut) ? dateDebut : from, 1, Integer::sum);
        // Les dates de fin sont incluses : la place se libère le lendemain.
                    if (to.isBefore(dateFin)) events.merge(to.plusDays(1), -1, Integer::sum);
                }
            }
        }
        int occupied = 0;
        int peak = 0;
        for (int delta : events.values()) {
            occupied += delta;
            peak = Math.max(peak, occupied);
        }
        return Math.max(0, capacity - peak);
    }

    private void renseignerLocation(java.sql.PreparedStatement statement, int offset) throws SQLException {
        statement.setDate(offset, java.sql.Date.valueOf(dateDebut));
        statement.setDate(offset + 1, java.sql.Date.valueOf(dateFin));
        statement.setString(offset + 2, codeChambre);
        statement.setString(offset + 3, codeAs);
        statement.setInt(offset + 4, idEtudiant);
    }

    public void delete() throws SQLException {
        String sql = "DELETE FROM FU_LOCATION WHERE idLocation = " + idLocation + ";";
        db.sqlExec(sql);
    }

    public int getIdLocation() {
        return idLocation;
    }

    public int getIdEtudiant() {
        return idEtudiant;
    }

    public void setIdEtudiant(int idEtudiant) {
        this.idEtudiant = idEtudiant;
    }

    public String getCodeChambre() {
        return codeChambre;
    }

    public void setCodeChambre(String codeChambre) {
        this.codeChambre = codeChambre;
    }

    public String getCodeAs() {
        return codeAs;
    }

    public void setCodeAs(String codeAs) {
        this.codeAs = codeAs;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public static LinkedHashMap<Integer, M_Location> getRecords(Db_mariadb db) throws SQLException {
        LinkedHashMap<Integer, M_Location> lesLocations = new LinkedHashMap<>();
        String sql = "SELECT * FROM FU_LOCATION ORDER BY idLocation ASC";
        ResultSet res = db.sqlSelect(sql);
        while (res.next()) {
            int cle = res.getInt("idLocation");
            LocalDate dateDebut = res.getDate("dateDebut").toLocalDate();
            LocalDate dateFin = res.getDate("dateFin").toLocalDate();
            String codeChambre = res.getString("codeChambre");
            String codeAs = res.getString("codeAs");
            int idEtudiant = res.getInt("idEtudiant");

            M_Location uneLocation = new M_Location(db, cle, dateDebut, dateFin, codeChambre, codeAs, idEtudiant);
            lesLocations.put(cle, uneLocation);
        }
        return lesLocations;
    }

    @Override
    public String toString() {
        return "M_Location{" + "idLocation=" + idLocation + ", dateDebut='" + dateDebut + "', dateFin='" + dateFin
                + "', codeChambre='" + codeChambre + "', codeAs='" + codeAs + "', idEtudiant=" + idEtudiant + '}';
    }

    public static void main(String[] args) throws Exception {
        Db_mariadb maBase;
        maBase = new Db_mariadb(System.getenv("FUTAIE_DB"), System.getenv("FUTAIE_USER"), System.getenv("FUTAIE_PASSWORD"));
        M_Location uneLocation;

        // Test ajout
//        uneLocation = new M_Location(maBase, 2, LocalDate.of(2023, 9, 02), LocalDate.of(2024, 6, 29), "304", "23-24", 2);
//        System.out.println(uneLocation.toString());
        //2eme constructeur
        uneLocation = new M_Location(maBase, LocalDate.of(2023, 9, 02), LocalDate.of(2024, 6, 30), "102", "23-24", 6);
        System.out.println(uneLocation.toString());
        // Test récupération par code
//        uneLocation = new M_Location(maBase, 1);
//        System.out.println(uneLocation.toString());

        //test update
//        uneLocation.setCodeChambre("302");
//        uneLocation.update();
        //test delete
//        uneLocation.delete();

        //Appel de getRecords
        LinkedHashMap<Integer, M_Location> lesLocations;

        lesLocations = M_Location.getRecords(maBase);

        //Parcourir le dictionnaire pour afficher son contenu
        for (Integer uneCle : lesLocations.keySet()) {
            uneLocation = lesLocations.get(uneCle);
            System.out.println(uneLocation.toString());
        }
    }
}
