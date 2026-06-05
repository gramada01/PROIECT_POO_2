package model;

public class Categorie {
    private int id;       // setat de BD dupa INSERT
    private String nume;
    private String descriere;

    public Categorie(String nume, String descriere) {
        this.nume = nume;
        this.descriere = descriere;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    @Override
    public String toString() {
        return "Categorie[" + nume + "]: " + descriere;
    }
}
