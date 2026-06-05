package repository;

import db.DatabaseConnection;
import model.Autor;
import model.Carte;
import model.Categorie;
import service.AuditService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarteRepository implements CrudRepository<Carte, Integer> {

    private static CarteRepository instance;
    private final Connection conn;

    private CarteRepository() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public static synchronized CarteRepository getInstance() {
        if (instance == null)
            instance = new CarteRepository();
        return instance;
    }

    // CREATE

    @Override
    public void save(Carte c) {
        // Autor si Categorie trebuie sa fie deja salvate in BD (au id != 0)
        if (c.getAutor() == null || c.getAutor().getId() == 0) {
            System.err.println("  [DB] Eroare: autorul cartii trebuie salvat in BD inainte.");
            return;
        }
        if (c.getCategorie() == null || c.getCategorie().getId() == 0) {
            System.err.println("  [DB] Eroare: categoria cartii trebuie salvata in BD inainte.");
            return;
        }
        String sql = "INSERT OR IGNORE INTO carti (titlu, an_publicare, disponibilitate, autor_id, categorie_id)" +
                " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getTitlu());
            ps.setInt(2, c.getAnPublicare());
            ps.setInt(3, c.getDisponibilitate());
            ps.setInt(4, c.getAutor().getId());
            ps.setInt(5, c.getCategorie().getId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                c.setId(keys.getInt(1));
                System.out.println("  [DB] Carte salvata: \"" + c.getTitlu() + "\" (id=" + c.getId() + ")");
            } else {
                findByTitlu(c.getTitlu()).ifPresent(existing -> c.setId(existing.getId()));
                System.out
                        .println("  [DB] Carte existenta reutilizata: \"" + c.getTitlu() + "\" (id=" + c.getId() + ")");
            }
            AuditService.getInstance().log("SAVE_CARTE");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare save carte: " + e.getMessage());
        }
    }

    public Optional<Carte> findByTitlu(String titlu) {
        String sql = buildSelectJoin() + " WHERE c.titlu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, titlu);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findByTitlu: " + e.getMessage());
        }
        return Optional.empty();
    }

    // READ

    @Override
    public Optional<Carte> findById(Integer id) {
        String sql = buildSelectJoin() + " WHERE c.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                AuditService.getInstance().log("FIND_CARTE_BY_ID");
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findById carte: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Carte> findAll() {
        List<Carte> lista = new ArrayList<>();
        String sql = buildSelectJoin() + " ORDER BY c.titlu";
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next())
                lista.add(mapRow(rs));
            AuditService.getInstance().log("FIND_ALL_CARTI");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare findAll carti: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE

    @Override
    public void update(Carte c) {
        String sql = "UPDATE carti SET titlu=?, an_publicare=?, disponibilitate=?, autor_id=?, categorie_id=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTitlu());
            ps.setInt(2, c.getAnPublicare());
            ps.setInt(3, c.getDisponibilitate());
            ps.setInt(4, c.getAutor().getId());
            ps.setInt(5, c.getCategorie().getId());
            ps.setInt(6, c.getId());
            int rows = ps.executeUpdate();
            AuditService.getInstance().log("UPDATE_CARTE");
            if (rows > 0)
                System.out.println("  [DB] Carte actualizata: \"" + c.getTitlu() + "\"");
            else
                System.out.println("  [DB] Nicio carte cu id=" + c.getId() + " gasita.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare update carte: " + e.getMessage());
        }
    }

    // DELETE

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM carti WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            AuditService.getInstance().log("DELETE_CARTE");
            System.out.println("  [DB] Carte cu id=" + id + " stearsa.");
        } catch (SQLException e) {
            System.err.println("  [DB] Eroare delete carte: " + e.getMessage());
        }
    }

    // helpers

    private String buildSelectJoin() {
        return "SELECT c.id, c.titlu, c.an_publicare, c.disponibilitate," +
                "       a.id AS a_id, a.nume AS a_nume, a.prenume AS a_prenume," +
                "       a.nationalitate, a.an_nastere," +
                "       cat.id AS cat_id, cat.nume AS cat_nume, cat.descriere AS cat_desc" +
                "  FROM carti c" +
                "  LEFT JOIN autori    a   ON c.autor_id     = a.id" +
                "  LEFT JOIN categorii cat ON c.categorie_id = cat.id";
    }

    private Carte mapRow(ResultSet rs) throws SQLException {
        Autor autor = new Autor(
                rs.getString("a_nume"),
                rs.getString("a_prenume"),
                rs.getString("nationalitate"),
                rs.getInt("an_nastere"));
        autor.setId(rs.getInt("a_id"));

        Categorie cat = new Categorie(rs.getString("cat_nume"), rs.getString("cat_desc"));
        cat.setId(rs.getInt("cat_id"));

        Carte carte = new Carte(
                rs.getString("titlu"),
                rs.getInt("an_publicare"),
                rs.getInt("disponibilitate"),
                autor,
                cat);
        carte.setId(rs.getInt("id"));
        return carte;
    }
}
