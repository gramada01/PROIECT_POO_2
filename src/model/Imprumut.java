package model;

import java.time.LocalDate;

public class Imprumut {
    private Cititor cititor;
    private Carte carte;
    private LocalDate dataImprumut;
    private LocalDate dataReturnare;
    private boolean returnat;

    public Imprumut(Cititor cititor, Carte carte) {
        this.cititor = cititor;
        this.carte = carte;
        this.dataImprumut = LocalDate.now();
        this.returnat = false;
        this.dataReturnare = null;
    }

    public Cititor getCititor() { return cititor; }
    public Carte getCarte() { return carte; }
    public LocalDate getDataImprumut() { return dataImprumut; }
    public LocalDate getDataReturnare() { return dataReturnare; }
    public boolean isReturnat() { return returnat; }

    public void marcheazaReturnat() {
        this.returnat = true;
        this.dataReturnare = LocalDate.now();
    }

    @Override
    public String toString() {
        String status = returnat
                ? "Returnat pe " + dataReturnare
                : "In curs (imprumutat: " + dataImprumut + ")";
        return cititor.getNumeComplet() + " -> \"" + carte.getTitlu() + "\" | " + status;
    }
}
