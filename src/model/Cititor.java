package model;

public class Cititor extends Persoana {
    private String email;

    public Cititor(String nume, String prenume, String email) {
        super(nume, prenume);
        this.email = email;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "Cititor: " + nume + " " + prenume + " (" + email + ")";
    }
}