package service;

import model.*;
import java.util.*;

public class BibliotecaService {
    private List<Carte> listaCarti = new ArrayList<>();

    private Set<Cititor> setCititori = new HashSet<>();

    private List<Recenzie> listaRecenzii = new ArrayList<>();

    public void adaugaCarte(Carte carte) {
        listaCarti.add(carte);
        System.out.println("Carte adaugata: " + carte.getTitlu());
    }

    public void afiseazaCarti() {
        System.out.println("--- Toate cartile ---");
        for (Carte c : listaCarti) {
            System.out.println(c);
        }
    }

    public void afiseazaCartiSortateDupaAn() {
        System.out.println("--- Carti sortate dupa an ---");
        Set<Carte> cartiSortate = new TreeSet<>(listaCarti);
        for (Carte c : cartiSortate) {
            System.out.println(c);
        }
    }

    public void adaugaCititor(Cititor cititor) {
        setCititori.add(cititor);
        System.out.println("Cititor adaugat: " + cititor.getNume());
    }

    public void afiseazaCititori() {
        System.out.println("--- Lista Cititori ---");
        for (Cititor c : setCititori) {
            System.out.println(c);
        }
    }

    public void imprumutaCarte(String titlu, Cititor cititor) {
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte != null && carte.getDisponibilitate() > 0) {
            carte.setDisponibilitate(carte.getDisponibilitate() - 1);
            System.out.println(cititor.getNume() + " a imprumutat cartea: " + titlu);
        } else {
            System.out.println("Cartea nu este disponibila.");
        }
    }

    public void returneazaCarte(String titlu) {
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte != null) {
            carte.setDisponibilitate(carte.getDisponibilitate() + 1);
            System.out.println("Cartea " + titlu + " a fost returnata.");
        }
    }

    public void adaugaRecenzie(String titlu, int nota, String comentariu) {
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte != null) {
            Recenzie r = new Recenzie(nota, comentariu, carte);
            listaRecenzii.add(r);
            System.out.println("Recenzie adaugata pentru: " + titlu);
        }
    }

    public void afiseazaRecenzii() {
        System.out.println("--- Lista Recenzii ---");
        for (Recenzie r : listaRecenzii) {
            System.out.println(r);
        }
    }

    public Carte cautaCarteDupaTitlu(String titlu) {
        for (Carte c : listaCarti) {
            if (c.getTitlu().equalsIgnoreCase(titlu)) {
                return c;
            }
        }
        return null;
    }

    public void stergeCarte(String titlu) {
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte != null) {
            listaCarti.remove(carte);
            System.out.println("Cartea a fost stearsa.");
        }
    }
}