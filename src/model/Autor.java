package model;

public class Autor extends Persoana {
    private int id;       // setat de BD dupa INSERT
    private String nationalitate;
    private int anNastere;

    public Autor(String nume, String prenume, String nationalitate, int anNastere) {
        super(nume, prenume);
        this.nationalitate = nationalitate;
        this.anNastere = anNastere;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNationalitate() { return nationalitate; }
    public void setNationalitate(String nationalitate) { this.nationalitate = nationalitate; }
    public int getAnNastere() { return anNastere; }
    public void setAnNastere(int anNastere) { this.anNastere = anNastere; }

    @Override
    public String toString() {
        return prenume + " " + nume + " (" + nationalitate + ", n. " + anNastere + ")";
    }
}