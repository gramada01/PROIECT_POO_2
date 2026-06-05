package model;

public class Recenzie {
    private int nota;
    private String comentariu;
    private Carte carte;
    private Cititor cititor;

    public Recenzie(int nota, String comentariu, Carte carte, Cititor cititor) {
        this.nota = nota;
        this.comentariu = comentariu;
        this.carte = carte;
        this.cititor = cititor;
    }

    public int getNota() { return nota; }
    public String getComentariu() { return comentariu; }
    public Carte getCarte() { return carte; }
    public Cititor getCititor() { return cititor; }

    @Override
    public String toString() {
        return "[" + cititor.getNumeComplet() + "] " + nota + "/10 - \"" + comentariu + "\"";
    }
}