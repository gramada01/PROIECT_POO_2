package main;

import model.Autor;
import model.Carte;
import model.Cititor;
import service.BibliotecaService;

public class Main {
    public static void main(String[] args) {
        BibliotecaService service = new BibliotecaService();

        Autor autor1 = new Autor("Eminescu", "Mihai", "Roman");
        Autor autor2 = new Autor("Creanga", "Ion", "Roman");

        Carte carte1 = new Carte("Poezii", 1883, 5, autor1);
        Carte carte2 = new Carte("Amintiri din copilarie", 1892, 3, autor2);
        Carte carte3 = new Carte("Luceafarul", 1883, 2, autor1);

        Cititor cititor1 = new Cititor("Popescu", "Ion", "ion.popescu@email.com");

        service.adaugaCarte(carte1);
        service.adaugaCarte(carte2);
        service.adaugaCarte(carte3);

        service.adaugaCititor(cititor1);

        System.out.println();
        service.afiseazaCarti();

        System.out.println();
        service.afiseazaCartiSortateDupaAn();

        System.out.println();
        service.imprumutaCarte("Poezii", cititor1);
        service.afiseazaCarti();

        System.out.println();
        service.returneazaCarte("Poezii");
        service.afiseazaCarti();

        System.out.println();
        service.adaugaRecenzie("Amintiri din copilarie", 10, "Superba!");
        service.afiseazaRecenzii();
    }
}