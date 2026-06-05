package repository;

import db.DatabaseConnection;
import model.Cititor;
import service.AuditService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CititorRepository implements CrudRepository<Cititor, Integer> {

    private static CititorRepository instance;
    private final Connection conn;

    private CititorRepository() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public static synchronized CititorRepository getInstance() {
        if (instance == null)
            instance = new CititorRepository();
        return instance;
    }

    // CREATE

    @Override
    public void save(Cititor c) {
        String sqlInsert = "INSERT OR IGNORE INTO cititori (nume, prenume, email) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                c.setId(keys.getInt(1));
                System.out.println("  [DB] Cititor salvat: " + c.getNumeComplet() + " (id=" + c.getId() + ")");
            } else {
                findByEmail(c.getEmail()).ifPresent(existing -> c.setId(existing.getId()));
                System.out.println(
                        "  [DB] Cititor existent reutilizat: " + c.getNumeComplet() + " (id=" + c.getId() + ")");
            }
            AuditService.getInstance().log("SAVE_CITITOR");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare save cititor: " + e.getMessage());
        }
    }

    public Optional<Cititor> findByEmail(String email) {
        String sql = "SELECT * FROM cititori WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findByEmail: " + e.getMessage());
        }
        return Optional.empty();
    }

    // READ

    @Override
    public Optional<Cititor> findById(Integer id) {
        String sql = "SELECT * FROM cititori WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                AuditService.getInstance().log("FIND_CITITOR_BY_ID");
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findById cititor: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Cititor> findAll() {
        List<Cititor> lista = new ArrayList<>();
        String sql = "SELECT * FROM cititori ORDER BY nume, prenume";
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next())
                lista.add(mapRow(rs));
            AuditService.getInstance().log("FIND_ALL_CITITORI");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findAll cititori: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE

    @Override
    public void update(Cititor c) {
        String sql = "UPDATE cititori SET nume=?, prenume=?, email=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getId());
            int rows = ps.executeUpdate();
            AuditService.getInstance().log("UPDATE_CITITOR");
            if (rows > 0)
                System.out.println("  [DB] Cititor actualizat: " + c.getNumeComplet());
            else
                System.out.println("  [DB] Niciun cititor cu id=" + c.getId() + " gasit.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare update cititor: " + e.getMessage());
        }
    }

    // DELETE

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM cititori WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            AuditService.getInstance().log("DELETE_CITITOR");
            System.out.println("  [DB] Cititor cu id=" + id + " sters.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare delete cititor: " + e.getMessage());
        }
    }

    // helper

    private Cititor mapRow(ResultSet rs) throws SQLException {
        Cititor c = new Cititor(
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("email"));
        c.setId(rs.getInt("id")); // suprascriem id-ul generat de contor cu cel din BD
        return c;
    }
}
