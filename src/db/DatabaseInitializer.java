package db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        String createCategorii = "CREATE TABLE IF NOT EXISTS categorii (" +
                "  id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  nume        TEXT    NOT NULL UNIQUE," +
                "  descriere   TEXT" +
                ")";

        String createAutori = "CREATE TABLE IF NOT EXISTS autori (" +
                "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  nume          TEXT    NOT NULL," +
                "  prenume       TEXT    NOT NULL," +
                "  nationalitate TEXT," +
                "  an_nastere    INTEGER" +
                ")";

        String createCarti = "CREATE TABLE IF NOT EXISTS carti (" +
                "  id              INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  titlu           TEXT    NOT NULL UNIQUE," +
                "  an_publicare    INTEGER," +
                "  disponibilitate INTEGER DEFAULT 1," +
                "  autor_id        INTEGER," +
                "  categorie_id    INTEGER," +
                "  FOREIGN KEY (autor_id)     REFERENCES autori(id)    ON DELETE SET NULL," +
                "  FOREIGN KEY (categorie_id) REFERENCES categorii(id) ON DELETE SET NULL" +
                ")";

        String createCititori = "CREATE TABLE IF NOT EXISTS cititori (" +
                "  id      INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  nume    TEXT NOT NULL," +
                "  prenume TEXT NOT NULL," +
                "  email   TEXT UNIQUE" +
                ")";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createCategorii);
            stmt.execute(createAutori);
            stmt.execute(createCarti);
            stmt.execute(createCititori);
            System.out.println("[DB] Tabelele au fost initializate cu succes.");
        } catch (SQLException e) {
            throw new RuntimeException("[DB] Eroare la initializarea tabelelor: " + e.getMessage(), e);
        }
    }
}
