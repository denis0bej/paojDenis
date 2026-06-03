package com.pao.project.banca;

import com.pao.project.banca.model.*;
import com.pao.project.banca.repository.CardRepository;
import com.pao.project.banca.repository.ClientRepository;
import com.pao.project.banca.repository.TranzactieRepository;
import com.pao.project.banca.service.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        BancaService banca = BancaService.getInstance();
        CardService cardService = CardService.getInstance();

        // 1. Adaugarea unui client nou in sistem.
        System.out.println("--- 1. Adaugarea unui client nou in sistem ---");
        Client c1 = new Client("123", "Ionescu Andrei", "Bucuresti", "0722");
        Client c2 = new Client("456", "Popescu Maria", "Cluj", "0733");
        banca.adaugaClient(c2);
        banca.adaugaClient(c1);
        System.out.println("Clientii Ionescu Andrei si Popescu Maria au fost adaugati.\n");

        // 2. Deschiderea unui cont curent pentru un client.
        System.out.println("--- 2. Deschiderea unui cont curent pentru un client ---");
        banca.deschideCont(new ContCurent("RO01BANC", c1, 1000));
        banca.deschideCont(new ContCurentPremium("RO02BANC", c2));
        System.out.println("Conturile curente au fost deschise cu succes.\n");

        // 3. Deschiderea unui cont de economii pentru un client.
        System.out.println("--- 3. Deschiderea unui cont de economii pentru un client ---");
        banca.deschideCont(new ContEconomii("RO03BANC", c1, 0.05));
        System.out.println("Contul de economii a fost deschis pentru Ionescu Andrei.\n");

        // 4. Emiterea unui card atasat unui anumit cont bancar.
        System.out.println("--- 4. Emiterea unui card atasat unui anumit cont bancar ---");
        cardService.emiteCard("1111-2222-3333-4444", "RO01BANC");
        cardService.emiteCard("5555-6666-7777-8888", "RO01BANC");
        System.out.println();

        // 5. Efectuarea unei depuneri de numerar intr-un cont.
        System.out.println("--- 5. Efectuarea unei depuneri de numerar intr-un cont ---");
        banca.efectueazaDepunere("RO01BANC", 5000);
        System.out.println();

        // 6. Efectuarea unui transfer bancar intre doua conturi (pe baza IBAN-ului).
        System.out.println("--- 6. Efectuarea unui transfer bancar intre doua conturi ---");
        try {
            banca.efectueazaTransfer("RO01BANC", "RO02BANC", 1200);
            System.out.println("Transfer de 1200 RON efectuat cu succes intre RO01BANC si RO02BANC.\n");
        } catch (Exception e) {
            System.out.println("Eroare la transfer: " + e.getMessage() + "\n");
        }

        // 7. Cautarea unui cont specific folosind IBAN-ul.
        System.out.println("--- 7. Cautarea unui cont specific folosind IBAN-ul ---");
        try {
            ContBancar cautat = banca.gasesteCont("RO01BANC");
            System.out.println("Cont gasit: " + cautat.getIban() + " | Sold: " + cautat.getSold() + "\n");
        } catch (RuntimeException e) {
            System.out.println(e.getMessage() + "\n");
        }

        // 8. Afisarea tuturor clientilor bancii, sortati alfabetic dupa nume.
        System.out.println("--- 8. Afisarea tuturor clientilor bancii, sortati alfabetic ---");
        banca.afiseazaTotiClientii();
        System.out.println();

        // 9. Listarea tuturor conturilor detinute de un anumit client.
        System.out.println("--- 9. Listarea tuturor conturilor detinute de un anumit client ---");
        System.out.println("Conturile clientului Ionescu Andrei (CNP: 123):");
        List<ContBancar> conturiIonescu = banca.getConturiClient("123");
        conturiIonescu.forEach(c -> System.out.println("- " + c.getIban() + " | Sold: " + c.getSold()));
        System.out.println();

        // 10. Afisarea istoricului de tranzactii (extrasului de cont) pentru un anumit cont.
        System.out.println("--- 10. Afisarea istoricului de tranzactii (extrasul de cont) ---");
        System.out.println("Extras de cont pentru RO01BANC:");
        banca.getIstoricTranzactii("RO01BANC").forEach(System.out::println);
        System.out.println();


        System.out.println("=== DEMONSTRARE SERVICII ===\n");

        System.out.println("--- Cautare card specific ---");
        try {
            Card cardGasit = cardService.gasesteCard("1111-2222-3333-4444");
            System.out.println("Am cautat si gasit cardul: " + cardGasit);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n--- Listare toate cardurile din sistem ---");
        cardService.afiseazaToateCardurile();

        System.out.println("\n--- Testare operatii de stergere (Cont, Client, Card) ---");
        System.out.println("Inchidem contul RO02BANC...");
        banca.inchideCont("RO02BANC");

        System.out.println("Stergem clientul Popescu Maria (CNP: 456)...");
        banca.stergeClient("456");

        System.out.println("Anulam cardul 5555-6666-7777-8888...");
        cardService.anuleazaCard("5555-6666-7777-8888");

        System.out.println("\n--- Verificare finala dupa stergeri ---");
        banca.afiseazaTotiClientii();
        cardService.afiseazaToateCardurile();


        System.out.println("\n=== INTEROGARI SQL CU JOIN ===\n");

        System.out.println("--- JOIN 1: Clienti cu numar de conturi si sold total ---");
        new ClientRepository().getClientiCuStatisticiConturi().forEach(System.out::println);

        System.out.println("\n--- JOIN 2: Carduri cu numele clientului titular ---");
        new CardRepository().getCarduriCuNumeClient().forEach(System.out::println);

        System.out.println("\n--- JOIN 3: Tranzactii cu numele clientilor sursa si destinatie ---");
        new TranzactieRepository().getTranzactiiCuNumeClienti().forEach(System.out::println);
    }
}
