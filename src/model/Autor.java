package model;

public class Autor extends Persoana {
    private String nationalitate;

    public Autor(String nume, String prenume, String nationalitate) {
        super(nume, prenume);
        this.nationalitate = nationalitate;
    }
    public String getNationalitate() { return nationalitate; }
    public void setNationalitate(String nationalitate) { this.nationalitate = nationalitate; }
}