package main;

import db.DatabaseConnection;
import db.DatabaseInitializer;
import model.*;
import repository.*;
import service.AuditService;
import service.BibliotecaService;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {

        AuditService.getInstance(); // porneste fisierul audit.csv
        DatabaseInitializer.initialize(); // creeaza tabelele (daca nu exista)

        BibliotecaService service = new BibliotecaService();

        Categorie roman = new Categorie("Roman", "Fictiune literara lunga");
        Categorie poezie = new Categorie("Poezie", "Opere lirice si poetice");
        Categorie informatica = new Categorie("Informatica", "Carti tehnice de specialitate");

        Autor eminescu = new Autor("Eminescu", "Mihai", "Roman", 1850);
        Autor creanga = new Autor("Creanga", "Ion", "Roman", 1837);
        Autor knuth = new Autor("Knuth", "Donald", "American", 1938);
        Autor caragiale = new Autor("Caragiale", "Ion Luca", "Roman", 1852);

        Carte c1 = new Carte("Poezii", 1883, 5, eminescu, poezie);
        Carte c2 = new Carte("Amintiri din copilarie", 1892, 3, creanga, roman);
        Carte c3 = new Carte("Luceafarul", 1883, 2, eminescu, poezie);
        Carte c4 = new Carte("The Art of Computer Programming", 1968, 1, knuth, informatica);
        Carte c5 = new Carte("O scrisoare pierduta", 1884, 4, caragiale, roman);
        Carte c6 = new Carte("Dorinta", 1876, 3, eminescu, poezie);

        Cititor ion = new Cititor("Popescu", "Ion", "ion.popescu@email.com");
        Cititor maria = new Cititor("Ionescu", "Maria", "maria.ionescu@email.com");
        Cititor alex = new Cititor("Dumitrescu", "Alex", "alex.d@email.com");

        MembruPersonal bib1 = new MembruPersonal("Moldovan", "Elena", "Bibliotecar", 3500.0);
        MembruPersonal bib2 = new MembruPersonal("Popa", "Andrei", "Administrator", 4200.0);

        service.adaugaCarte(c1);
        service.adaugaCarte(c2);
        service.adaugaCarte(c3);
        service.adaugaCarte(c4);
        service.adaugaCarte(c5);
        service.adaugaCarte(c6);
        service.adaugaCititor(ion);
        service.adaugaCititor(maria);
        service.adaugaCititor(alex);
        service.adaugaMembruPersonal(bib1);
        service.adaugaMembruPersonal(bib2);

        System.out.println("\n========== AFISARE ==========");
        service.afiseazaCarti();
        System.out.println();
        service.afiseazaCartiSortateDupaAn();
        System.out.println();
        service.afiseazaToateCartiPeCategorie();

        System.out.println("\n========== CAUTARI ==========");
        service.cautaCartiDupaAutor("Eminescu");

        System.out.println("\n========== IMPRUMUTURI ==========");
        service.imprumutaCarte("Poezii", ion);
        service.imprumutaCarte("Amintiri din copilarie", ion);
        service.imprumutaCarte("The Art of Computer Programming", maria);
        service.imprumutaCarte("Poezii", maria);
        service.imprumutaCarte("Luceafarul", alex);
        service.imprumutaCarte("The Art of Computer Programming", alex); // indisponibila
        System.out.println();
        service.returneazaCarte("Amintiri din copilarie", ion);
        System.out.println();
        service.afiseazaIstoricCititor(ion);
        service.afiseazaIstoricCititor(maria);

        System.out.println("\n========== RECENZII ==========");
        service.adaugaRecenzie("Poezii", ion, 10, "Capodopera absoluta!");
        service.adaugaRecenzie("Poezii", maria, 9, "Magnifica dar densa.");
        service.adaugaRecenzie("Amintiri din copilarie", ion, 8, "Nostalgic si plin de umor.");
        service.adaugaRecenzie("The Art of Computer Programming", maria, 10, "Biblia programatorilor.");
        service.adaugaRecenzie("Poezii", alex, 15, "Nota invalida!"); // eroare validare
        System.out.println();
        service.afiseazaRecenziiCarte("Poezii");
        System.out.println();
        service.getTopCartiDupaNotaMedie(4);

        System.out.println("\n========== STERGERE IN MEMORIE ==========");
        service.stergeCarte("Dorinta");
        service.afiseazaCartiDinCategorie("Poezie");

        System.out.println();
        service.afiseazaStatistici();

        System.out.println("\n\n========================================================");
        System.out.println("    JDBC — PERSISTENTA IN BAZA DE DATE SQLite");
        System.out.println("========================================================");

        CategorieRepository catRepo = CategorieRepository.getInstance();
        AutorRepository autorRepo = AutorRepository.getInstance();
        CititorRepository citRepo = CititorRepository.getInstance();
        CarteRepository carteRepo = CarteRepository.getInstance();

        System.out.println("\n--- CREATE ---");
        Categorie dbRoman = new Categorie("Roman", "Fictiune literara");
        Categorie dbPoetrie = new Categorie("Poezie", "Opere poetice");
        Categorie dbStiinta = new Categorie("Stiinta", "Carti stiintifice");
        catRepo.save(dbRoman);
        catRepo.save(dbPoetrie);
        catRepo.save(dbStiinta);

        Autor dbEminescu = new Autor("Eminescu", "Mihai", "Roman", 1850);
        Autor dbCreanga = new Autor("Creanga", "Ion", "Roman", 1837);
        Autor dbSagan = new Autor("Sagan", "Carl", "American", 1934);
        autorRepo.save(dbEminescu);
        autorRepo.save(dbCreanga);
        autorRepo.save(dbSagan);

        Cititor dbIon = new Cititor("Popescu", "Ion", "ion.db@email.com");
        Cititor dbMaria = new Cititor("Ionescu", "Maria", "maria.db@email.com");
        citRepo.save(dbIon);
        citRepo.save(dbMaria);

        Carte dbC1 = new Carte("Poezii", 1883, 5, dbEminescu, dbPoetrie);
        Carte dbC2 = new Carte("Amintiri din copilarie", 1892, 3, dbCreanga, dbRoman);
        Carte dbC3 = new Carte("Cosmos", 1980, 2, dbSagan, dbStiinta);
        carteRepo.save(dbC1);
        carteRepo.save(dbC2);
        carteRepo.save(dbC3);

        // ---- READ ----
        System.out.println("\n--- READ (findAll) ---");
        System.out.println("  Categorii in BD:");
        catRepo.findAll().forEach(c -> System.out.println("    " + c));

        System.out.println("  Autori in BD:");
        autorRepo.findAll().forEach(a -> System.out.println("    " + a));

        System.out.println("  Cititori in BD:");
        citRepo.findAll().forEach(c -> System.out.println("    " + c));

        System.out.println("  Carti in BD:");
        carteRepo.findAll().forEach(c -> System.out.println("    " + c));

        System.out.println("\n--- READ (findById) ---");
        Optional<Autor> gasit = autorRepo.findById(dbEminescu.getId());
        gasit.ifPresent(a -> System.out.println("  Gasit autor cu id=" + a.getId() + ": " + a));

        Optional<Carte> carteGasita = carteRepo.findById(dbC1.getId());
        carteGasita.ifPresent(c -> System.out.println("  Gasita carte cu id=" + c.getId() + ": " + c));

        // ---- UPDATE ----
        System.out.println("\n--- UPDATE ---");
        dbMaria.setEmail("maria.updated@email.com");
        citRepo.update(dbMaria);

        dbC3.setDisponibilitate(10);
        carteRepo.update(dbC3);

        dbStiinta.setDescriere("Carti stiintifice actualizate");
        catRepo.update(dbStiinta);

        System.out.println("  Cititori dupa update:");
        citRepo.findAll().forEach(c -> System.out.println("    " + c));
        System.out.println("  Carti dupa update:");
        carteRepo.findAll().forEach(c -> System.out.println("    " + c));

        // ---- DELETE ----
        System.out.println("\n--- DELETE ---");
        carteRepo.delete(dbC3.getId()); // stergem Cosmos
        autorRepo.delete(dbSagan.getId()); // stergem Carl Sagan

        System.out.println("  Carti ramase in BD:");
        carteRepo.findAll().forEach(c -> System.out.println("    " + c));
        System.out.println("  Autori ramasi in BD:");
        autorRepo.findAll().forEach(a -> System.out.println("    " + a));

        System.out.println("\n\n========== CONTINUT FISIER AUDIT (audit.csv) ==========");
        try (BufferedReader br = new BufferedReader(new FileReader("audit.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("  " + line);
            }
        } catch (IOException e) {
            System.err.println("Nu s-a putut citi fisierul de audit: " + e.getMessage());
        }

        DatabaseConnection.getInstance().close();
    }
}