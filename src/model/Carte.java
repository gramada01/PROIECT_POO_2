package model;

public class Carte implements Comparable<Carte> {
    private String titlu;
    private int anPublicare;
    private int disponibilitate;
    private Autor autor;

    public Carte(String titlu, int anPublicare, int disponibilitate, Autor autor) {
        this.titlu = titlu;
        this.anPublicare = anPublicare;
        this.disponibilitate = disponibilitate;
        this.autor = autor;
    }

    public String getTitlu() { return titlu; }
    public int getAnPublicare() { return anPublicare; }
    public int getDisponibilitate() { return disponibilitate; }
    public void setDisponibilitate(int disponibilitate) { this.disponibilitate = disponibilitate; }
    public Autor getAutor() { return autor; }

    @Override
    public int compareTo(Carte altaCarte) {
        int rezultatAn = Integer.compare(this.anPublicare, altaCarte.getAnPublicare());

        if (rezultatAn == 0) {
            return this.titlu.compareToIgnoreCase(altaCarte.getTitlu());
        }
        return rezultatAn;
    }

    @Override
    public String toString() {
        return titlu + " (" + anPublicare + ") - Bucati: " + disponibilitate;
    }
}