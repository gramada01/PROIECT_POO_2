package model;

public class MembruPersonal extends Persoana {
    private String rol;
    private double salariu;

    public MembruPersonal(String nume, String prenume, String rol, double salariu) {
        super(nume, prenume);
        this.rol = rol;
        this.salariu = salariu;
    }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public double getSalariu() { return salariu; }
    public void setSalariu(double salariu) { this.salariu = salariu; }

    @Override
    public String toString() {
        return "Personal: " + prenume + " " + nume + " [" + rol + "] - " + String.format("%.0f", salariu) + " RON";
    }
}
