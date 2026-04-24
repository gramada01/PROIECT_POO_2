package model;

public class Recenzie {
    private int nota;
    private String comentariu;
    private Carte carte;

    public Recenzie(int nota, String comentariu, Carte carte) {
        this.nota = nota;
        this.comentariu = comentariu;
        this.carte = carte;
    }

    @Override
    public String toString() {
        return "Recenzie pentru '" + carte.getTitlu() + "': Nota " + nota + " - " + comentariu;
    }
}