package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    // Fisierul .db e creat in directorul de unde se ruleaza aplicatia
    private static final String URL = "jdbc:sqlite:biblioteca.db";

    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            System.out.println("[DB] Conectat la SQLite: biblioteca.db");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[DB] Driver SQLite nu a fost gasit in classpath: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new RuntimeException("[DB] Nu s-a putut deschide baza de date: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Conexiunea a fost inchisa.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Eroare la inchiderea conexiunii: " + e.getMessage());
        }
    }
}
