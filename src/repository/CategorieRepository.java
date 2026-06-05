package repository;

import db.DatabaseConnection;
import model.Categorie;
import service.AuditService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieRepository implements CrudRepository<Categorie, Integer> {

    private static CategorieRepository instance;
    private final Connection conn;

    private CategorieRepository() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public static synchronized CategorieRepository getInstance() {
        if (instance == null)
            instance = new CategorieRepository();
        return instance;
    }

    // CREATE

    @Override
    public void save(Categorie c) {
        // INSERT OR IGNORE: daca exista deja (UNIQUE pe nume), nu face nimic
        String sqlInsert = "INSERT OR IGNORE INTO categorii (nume, descriere) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getDescriere());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                // Rand nou inserat
                c.setId(keys.getInt(1));
                System.out.println("  [DB] Categorie salvata: \"" + c.getNume() + "\" (id=" + c.getId() + ")");
            } else {
                // Rand deja exista — recuperam id-ul din BD
                findByNume(c.getNume()).ifPresent(existing -> c.setId(existing.getId()));
                System.out.println(
                        "  [DB] Categorie existenta reutilizata: \"" + c.getNume() + "\" (id=" + c.getId() + ")");
            }
            AuditService.getInstance().log("SAVE_CATEGORIE");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare save categorie: " + e.getMessage());
        }
    }

    public Optional<Categorie> findByNume(String nume) {
        String sql = "SELECT * FROM categorii WHERE nume = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nume);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findByNume categorie: " + e.getMessage());
        }
        return Optional.empty();
    }

    // READ

    @Override
    public Optional<Categorie> findById(Integer id) {
        String sql = "SELECT * FROM categorii WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                AuditService.getInstance().log("FIND_CATEGORIE_BY_ID");
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findById categorie: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Categorie> findAll() {
        List<Categorie> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorii ORDER BY nume";
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next())
                lista.add(mapRow(rs));
            AuditService.getInstance().log("FIND_ALL_CATEGORII");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findAll categorii: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE

    @Override
    public void update(Categorie c) {
        String sql = "UPDATE categorii SET nume = ?, descriere = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getDescriere());
            ps.setInt(3, c.getId());
            int rows = ps.executeUpdate();
            AuditService.getInstance().log("UPDATE_CATEGORIE");
            if (rows > 0)
                System.out.println("  [DB] Categorie actualizata: \"" + c.getNume() + "\"");
            else
                System.out.println("  [DB] Nicio categorie cu id=" + c.getId() + " gasita.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare update categorie: " + e.getMessage());
        }
    }

    // DELETE

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM categorii WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            AuditService.getInstance().log("DELETE_CATEGORIE");
            System.out.println("  [DB] Categorie cu id=" + id + " stearsa.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare delete categorie: " + e.getMessage());
        }
    }

    // helper

    private Categorie mapRow(ResultSet rs) throws SQLException {
        Categorie c = new Categorie(rs.getString("nume"), rs.getString("descriere"));
        c.setId(rs.getInt("id"));
        return c;
    }
}
