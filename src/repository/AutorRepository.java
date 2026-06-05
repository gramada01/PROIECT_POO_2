package repository;

import db.DatabaseConnection;
import model.Autor;
import service.AuditService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AutorRepository implements CrudRepository<Autor, Integer> {

    private static AutorRepository instance;
    private final Connection conn;

    private AutorRepository() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public static synchronized AutorRepository getInstance() {
        if (instance == null)
            instance = new AutorRepository();
        return instance;
    }

    // CREATE

    @Override
    public void save(Autor a) {
        // Verificam daca exista deja un autor cu acelasi nume + prenume
        Optional<Autor> existent = findByNumePrenume(a.getNume(), a.getPrenume());
        if (existent.isPresent()) {
            a.setId(existent.get().getId());
            System.out.println("  [DB] Autor existent reutilizat: " + a.getNumeComplet() + " (id=" + a.getId() + ")");
            AuditService.getInstance().log("SAVE_AUTOR");
            return;
        }
        String sql = "INSERT INTO autori (nume, prenume, nationalitate, an_nastere) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNume());
            ps.setString(2, a.getPrenume());
            ps.setString(3, a.getNationalitate());
            ps.setInt(4, a.getAnNastere());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                a.setId(keys.getInt(1));
            AuditService.getInstance().log("SAVE_AUTOR");
            System.out.println("  [DB] Autor salvat: " + a.getNumeComplet() + " (id=" + a.getId() + ")");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare save autor: " + e.getMessage());
        }
    }

    public Optional<Autor> findByNumePrenume(String nume, String prenume) {
        String sql = "SELECT * FROM autori WHERE nume = ? AND prenume = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nume);
            ps.setString(2, prenume);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findByNumePrenume autor: " + e.getMessage());
        }
        return Optional.empty();
    }

    // READ

    @Override
    public Optional<Autor> findById(Integer id) {
        String sql = "SELECT * FROM autori WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                AuditService.getInstance().log("FIND_AUTOR_BY_ID");
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findById autor: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Autor> findAll() {
        List<Autor> lista = new ArrayList<>();
        String sql = "SELECT * FROM autori ORDER BY nume, prenume";
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next())
                lista.add(mapRow(rs));
            AuditService.getInstance().log("FIND_ALL_AUTORI");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findAll autori: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE

    @Override
    public void update(Autor a) {
        String sql = "UPDATE autori SET nume=?, prenume=?, nationalitate=?, an_nastere=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNume());
            ps.setString(2, a.getPrenume());
            ps.setString(3, a.getNationalitate());
            ps.setInt(4, a.getAnNastere());
            ps.setInt(5, a.getId());
            int rows = ps.executeUpdate();
            AuditService.getInstance().log("UPDATE_AUTOR");
            if (rows > 0)
                System.out.println("  [DB] Autor actualizat: " + a.getNumeComplet());
            else
                System.out.println("  [DB] Niciun autor cu id=" + a.getId() + " gasit.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare update autor: " + e.getMessage());
        }
    }

    // DELETE

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM autori WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            AuditService.getInstance().log("DELETE_AUTOR");
            System.out.println("  [DB] Autor cu id=" + id + " sters.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare delete autor: " + e.getMessage());
        }
    }

    // helper

    private Autor mapRow(ResultSet rs) throws SQLException {
        Autor a = new Autor(
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("nationalitate"),
                rs.getInt("an_nastere"));
        a.setId(rs.getInt("id"));
        return a;
    }
}
