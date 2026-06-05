package model;

import java.util.Objects;

public class Cititor extends Persoana {
    private String email;
    private int id;
    private static int contor = 1;

    public Cititor(String nume, String prenume, String email) {
        super(nume, prenume);
        this.email = email;
        this.id = contor++;
    }

    /** Permite setarea id-ului atribuit de baza de date. */
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getId() { return id; }

    // equals si hashCode bazate pe id — necesar pentru a fi cheie in Map
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cititor)) return false;
        Cititor c = (Cititor) o;
        return this.id == c.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Cititor#" + id + ": " + prenume + " " + nume + " <" + email + ">";
    }
}