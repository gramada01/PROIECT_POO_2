package service;

import model.*;
import service.AuditService;

import java.util.*;

public class BibliotecaService {

    // Lista principala de carti (ArrayList — nesortata, in ordinea adaugarii)
    private List<Carte> listaCarti = new ArrayList<>();

    // Set de cititori (HashSet — fara duplicate, fara ordine garantata)
    private Set<Cititor> setCititori = new HashSet<>();

    // Map sortat dupa numele categoriei: categorie -> carti sortate dupa an
    // (TreeSet)
    private Map<String, TreeSet<Carte>> cartiPeCategorie = new TreeMap<>();

    // Istoric imprumuturi per cititor (Map: Cititor -> lista de Imprumuturi)
    private Map<Cititor, List<Imprumut>> istoricImprumuturi = new HashMap<>();

    // Personal biblioteca
    private List<MembruPersonal> personal = new ArrayList<>();

    // 1. Adauga o carte in sistem si in harta pe categorii
    public void adaugaCarte(Carte carte) {
        AuditService.getInstance().log("ADAUGA_CARTE");
        listaCarti.add(carte);
        String numeCat = (carte.getCategorie() != null)
                ? carte.getCategorie().getNume()
                : "Necategorizat";
        cartiPeCategorie.computeIfAbsent(numeCat, k -> new TreeSet<>()).add(carte);
        System.out.println("  [+] Carte adaugata: \"" + carte.getTitlu() + "\"");
    }

    // 2. Sterge o carte din sistem
    public void stergeCarte(String titlu) {
        AuditService.getInstance().log("STERGE_CARTE");
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte != null) {
            listaCarti.remove(carte);
            String numeCat = (carte.getCategorie() != null)
                    ? carte.getCategorie().getNume()
                    : "Necategorizat";
            TreeSet<Carte> set = cartiPeCategorie.get(numeCat);
            if (set != null)
                set.remove(carte);
            System.out.println("  [-] Cartea \"" + titlu + "\" a fost stearsa.");
        } else {
            System.out.println("  [!] Cartea \"" + titlu + "\" nu a fost gasita.");
        }
    }

    // 3. Afiseaza toate cartile (in ordinea adaugarii)
    public void afiseazaCarti() {
        AuditService.getInstance().log("AFISEAZA_CARTI");
        System.out.println("--- Toate cartile (" + listaCarti.size() + ") ---");
        if (listaCarti.isEmpty()) {
            System.out.println("  (nicio carte)");
            return;
        }
        for (Carte c : listaCarti) {
            System.out.println("  " + c);
        }
    }

    // 4. Afiseaza cartile sortate dupa an (foloseste Comparable<Carte>)
    public void afiseazaCartiSortateDupaAn() {
        AuditService.getInstance().log("AFISEAZA_CARTI_SORTATE_AN");
        System.out.println("--- Carti sortate dupa an de publicare ---");
        List<Carte> sorted = new ArrayList<>(listaCarti);
        Collections.sort(sorted); // foloseste compareTo din Carte
        for (Carte c : sorted) {
            System.out.println("  " + c);
        }
    }

    // 5. Afiseaza cartile dintr-o categorie (sortate dupa an — TreeSet)
    public void afiseazaCartiDinCategorie(String numeCat) {
        AuditService.getInstance().log("AFISEAZA_CARTI_CATEGORIE");
        System.out.println("--- Carti din categoria \"" + numeCat + "\" ---");
        TreeSet<Carte> set = cartiPeCategorie.get(numeCat);
        if (set == null || set.isEmpty()) {
            System.out.println("  Nicio carte in aceasta categorie.");
        } else {
            for (Carte c : set) {
                System.out.println("  " + c);
            }
        }
    }

    // 6. Afiseaza toate categoriile cu cartile lor (Map sortat - TreeMap)
    public void afiseazaToateCartiPeCategorie() {
        AuditService.getInstance().log("AFISEAZA_CARTI_PE_CATEGORII");
        System.out.println("--- Carti grupate pe categorie ---");
        for (Map.Entry<String, TreeSet<Carte>> entry : cartiPeCategorie.entrySet()) {
            System.out.println("  [" + entry.getKey() + "] (" + entry.getValue().size() + " carti)");
            for (Carte c : entry.getValue()) {
                System.out.println("    " + c);
            }
        }
    }

    // 7. Cauta carti dupa autor
    public List<Carte> cautaCartiDupaAutor(String numeAutor) {
        AuditService.getInstance().log("CAUTA_CARTI_AUTOR");
        List<Carte> rezultat = new ArrayList<>();
        for (Carte c : listaCarti) {
            if (c.getAutor().getNume().equalsIgnoreCase(numeAutor)
                    || c.getAutor().getPrenume().equalsIgnoreCase(numeAutor)) {
                rezultat.add(c);
            }
        }
        System.out.println("--- Carti de \"" + numeAutor + "\" (" + rezultat.size() + " rezultate) ---");
        if (rezultat.isEmpty())
            System.out.println("  Niciun rezultat.");
        else
            rezultat.forEach(c -> System.out.println("  " + c));
        return rezultat;
    }

    // 8. Cauta o carte dupa titlu (returnare directa, folosita intern) */
    public Carte cautaCarteDupaTitlu(String titlu) {
        AuditService.getInstance().log("CAUTA_CARTE_TITLU");
        for (Carte c : listaCarti) {
            if (c.getTitlu().equalsIgnoreCase(titlu))
                return c;
        }
        return null;
    }

    // 9. Returneaza top N carti dupa nota medie (Evaluabil)
    public List<Carte> getTopCartiDupaNotaMedie(int n) {
        AuditService.getInstance().log("TOP_CARTI_NOTA_MEDIE");
        List<Carte> sorted = new ArrayList<>(listaCarti);
        sorted.sort((a, b) -> Double.compare(b.getNotaMedie(), a.getNotaMedie()));
        List<Carte> top = sorted.subList(0, Math.min(n, sorted.size()));
        System.out.println("--- Top " + n + " carti dupa nota medie ---");
        for (int i = 0; i < top.size(); i++) {
            Evaluabil ev = top.get(i);
            System.out.printf("  %d. \"%s\" — %.1f/10 (%d recenzii)%n",
                    i + 1, top.get(i).getTitlu(), ev.getNotaMedie(), ev.getNumarRecenzii());
        }
        return top;
    }

    // 10. Adauga un cititor
    public void adaugaCititor(Cititor cititor) {
        AuditService.getInstance().log("ADAUGA_CITITOR");
        setCititori.add(cititor);
        istoricImprumuturi.put(cititor, new ArrayList<>());
        System.out.println("  [+] Cititor adaugat: " + cititor.getNumeComplet());
    }

    // 11. Afiseaza toti cititorii
    public void afiseazaCititori() {
        AuditService.getInstance().log("AFISEAZA_CITITORI");
        System.out.println("--- Lista Cititori (" + setCititori.size() + ") ---");
        if (setCititori.isEmpty()) {
            System.out.println("  (niciun cititor)");
            return;
        }
        for (Cititor c : setCititori) {
            System.out.println("  " + c);
        }
    }

    // 12. Imprumuta o carte unui cititor
    public void imprumutaCarte(String titlu, Cititor cititor) {
        AuditService.getInstance().log("IMPRUMUTA_CARTE");
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte == null) {
            System.out.println("  [!] Cartea \"" + titlu + "\" nu a fost gasita.");
            return;
        }
        if (carte.getDisponibilitate() <= 0) {
            System.out.println("  [!] Cartea \"" + titlu + "\" nu este disponibila momentan.");
            return;
        }
        carte.setDisponibilitate(carte.getDisponibilitate() - 1);
        Imprumut imprumut = new Imprumut(cititor, carte);
        istoricImprumuturi.computeIfAbsent(cititor, k -> new ArrayList<>()).add(imprumut);
        System.out.println("  [>] " + cititor.getNumeComplet() + " a imprumutat \"" + titlu + "\".");
    }

    // 13. Returneaza o carte (marcheaza imprumutul ca returnat)
    public void returneazaCarte(String titlu, Cititor cititor) {
        AuditService.getInstance().log("RETURNEAZA_CARTE");
        List<Imprumut> lista = istoricImprumuturi.get(cititor);
        if (lista == null) {
            System.out.println("  [!] Cititorul nu este inregistrat in sistem.");
            return;
        }
        for (Imprumut imp : lista) {
            if (imp.getCarte().getTitlu().equalsIgnoreCase(titlu) && !imp.isReturnat()) {
                imp.marcheazaReturnat();
                imp.getCarte().setDisponibilitate(imp.getCarte().getDisponibilitate() + 1);
                System.out.println("  [<] " + cititor.getNumeComplet() + " a returnat \"" + titlu + "\".");
                return;
            }
        }
        System.out.println("  [!] Nu exista un imprumut activ pentru \"" + titlu + "\" la acest cititor.");
    }

    // 14. Afiseaza istoricul de imprumuturi al unui cititor
    public void afiseazaIstoricCititor(Cititor cititor) {
        AuditService.getInstance().log("AFISEAZA_ISTORIC_CITITOR");
        System.out.println("--- Istoric imprumuturi: " + cititor.getNumeComplet() + " ---");
        List<Imprumut> lista = istoricImprumuturi.get(cititor);
        if (lista == null || lista.isEmpty()) {
            System.out.println("  Niciun imprumut inregistrat.");
        } else {
            for (Imprumut i : lista) {
                System.out.println("  " + i);
            }
        }
    }

    // 15. Adauga o recenzie scrisa de un cititor pentru o carte
    public void adaugaRecenzie(String titlu, Cititor cititor, int nota, String comentariu) {
        AuditService.getInstance().log("ADAUGA_RECENZIE");
        if (nota < 1 || nota > 10) {
            System.out.println("  [!] Nota trebuie sa fie intre 1 si 10.");
            return;
        }
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte == null) {
            System.out.println("  [!] Cartea nu a fost gasita.");
            return;
        }
        Recenzie r = new Recenzie(nota, comentariu, carte, cititor);
        carte.adaugaRecenzie(r);
        System.out.println("  [★] " + cititor.getNumeComplet() + " a lasat o recenzie pentru \"" + titlu + "\".");
    }

    // 16. Afiseaza toate recenziile pentru o carte + nota medie
    public void afiseazaRecenziiCarte(String titlu) {
        AuditService.getInstance().log("AFISEAZA_RECENZII_CARTE");
        Carte carte = cautaCarteDupaTitlu(titlu);
        if (carte == null) {
            System.out.println("  [!] Cartea nu a fost gasita.");
            return;
        }
        System.out.println("--- Recenzii pentru \"" + titlu + "\" ---");
        if (carte.getRecenzii().isEmpty()) {
            System.out.println("  Nicio recenzie inca.");
        } else {
            for (Recenzie r : carte.getRecenzii()) {
                System.out.println("  " + r);
            }
            System.out.printf("  >> Nota medie: %.1f/10 (%d recenzii)%n",
                    carte.getNotaMedie(), carte.getNumarRecenzii());
        }
    }

    // 17. Adauga un membru al personalului
    public void adaugaMembruPersonal(MembruPersonal m) {
        AuditService.getInstance().log("ADAUGA_MEMBRU_PERSONAL");
        personal.add(m);
        System.out.println("  [+] Membru personal adaugat: " + m.getNumeComplet() + " [" + m.getRol() + "]");
    }

    // 18. Afiseaza tot personalul
    public void afiseazaPersonal() {
        AuditService.getInstance().log("AFISEAZA_PERSONAL");
        System.out.println("--- Personal biblioteca (" + personal.size() + ") ---");
        for (MembruPersonal m : personal) {
            System.out.println("  " + m);
        }
    }

    // 19. Statistici generale despre starea bibliotecii
    public void afiseazaStatistici() {
        AuditService.getInstance().log("AFISEAZA_STATISTICI");
        long totalImprumuturi = 0;
        long active = 0;
        for (List<Imprumut> lista : istoricImprumuturi.values()) {
            totalImprumuturi += lista.size();
            for (Imprumut i : lista) {
                if (!i.isReturnat())
                    active++;
            }
        }

        int totalExemplare = 0;
        int totalRecenzii = 0;
        for (Carte c : listaCarti) {
            totalExemplare += c.getDisponibilitate();
            totalRecenzii += c.getNumarRecenzii();
        }

        System.out.println("=========== STATISTICI BIBLIOTECA ===========");
        System.out.println("  Carti inregistrate   : " + listaCarti.size());
        System.out.println("  Exemplare disponibile: " + totalExemplare);
        System.out.println("  Cititori              : " + setCititori.size());
        System.out.println("  Personal              : " + personal.size());
        System.out.println("  Categorii             : " + cartiPeCategorie.keySet());
        System.out.println("  Total imprumuturi     : " + totalImprumuturi + " (active: " + active + ")");
        System.out.println("  Total recenzii        : " + totalRecenzii);
        System.out.println("=============================================");
    }
}