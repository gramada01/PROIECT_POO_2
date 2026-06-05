package model;

import java.util.ArrayList;
import java.util.List;

public class Carte implements Comparable<Carte>, Evaluabil {
    private int id;       // setat de BD dupa INSERT
    private String titlu;
    private int anPublicare;
    private int disponibilitate;
    private Autor autor;
    private Categorie categorie;
    private List<Recenzie> recenzii;

    public Carte(String titlu, int anPublicare, int disponibilitate, Autor autor, Categorie categorie) {
        this.titlu = titlu;
        this.anPublicare = anPublicare;
        this.disponibilitate = disponibilitate;
        this.autor = autor;
        this.categorie = categorie;
        this.recenzii = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitlu() { return titlu; }
    public int getAnPublicare() { return anPublicare; }
    public int getDisponibilitate() { return disponibilitate; }
    public void setDisponibilitate(int disponibilitate) { this.disponibilitate = disponibilitate; }
    public Autor getAutor() { return autor; }
    public Categorie getCategorie() { return categorie; }
    public List<Recenzie> getRecenzii() { return recenzii; }

    public void adaugaRecenzie(Recenzie recenzie) {
        recenzii.add(recenzie);
    }

    // --- Implementare Evaluabil ---

    @Override
    public double getNotaMedie() {
        if (recenzii.isEmpty()) return 0.0;
        double suma = 0;
        for (Recenzie r : recenzii) {
            suma += r.getNota();
        }
        return suma / recenzii.size();
    }

    @Override
    public int getNumarRecenzii() {
        return recenzii.size();
    }

    // --- Implementare Comparable ---

    @Override
    public int compareTo(Carte altaCarte) {
        int cmpAn = Integer.compare(this.anPublicare, altaCarte.getAnPublicare());
        if (cmpAn != 0) return cmpAn;
        return this.titlu.compareToIgnoreCase(altaCarte.getTitlu());
    }

    @Override
    public String toString() {
        String cat = (categorie != null) ? " [" + categorie.getNume() + "]" : "";
        String nota = (recenzii.isEmpty()) ? "fara recenzii" : String.format("%.1f/10", getNotaMedie());
        return "\"" + titlu + "\" (" + anPublicare + ")" + cat
                + " | Autor: " + autor.getNumeComplet()
                + " | Bucati: " + disponibilitate
                + " | Nota: " + nota;
    }
}