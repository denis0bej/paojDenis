package com.pao.project.banca.service;

import com.pao.project.banca.model.Card;
import com.pao.project.banca.repository.CardRepository;

public class CardService {
    private static CardService instance;

    private final CardRepository cardRepository = new CardRepository();
    private final AuditService audit = AuditService.getInstance();

    private CardService() {}

    public static CardService getInstance() {
        if (instance == null) {
            instance = new CardService();
        }
        return instance;
    }

    public void emiteCard(String numarCard, String ibanAtasat) {
        if (cardRepository.findById(numarCard).isPresent()) {
            System.out.println("Eroare: Cardul cu numarul " + numarCard + " exista deja!");
            return;
        }
        cardRepository.save(new Card(numarCard, ibanAtasat));
        audit.log("emite_card");
        System.out.println("Card emis cu succes: " + numarCard + " pentru contul " + ibanAtasat);
    }

    public Card gasesteCard(String numarCard) {
        audit.log("gaseste_card");
        return cardRepository.findById(numarCard)
                .orElseThrow(() -> new RuntimeException("Cardul cu numarul " + numarCard + " nu a fost gasit!"));
    }

    public void anuleazaCard(String numarCard) {
        if (cardRepository.findById(numarCard).isEmpty()) {
            System.out.println("Eroare la anulare: Cardul " + numarCard + " nu exista!");
            return;
        }
        cardRepository.delete(numarCard);
        audit.log("anuleaza_card");
        System.out.println("Cardul " + numarCard + " a fost anulat/sters din sistem.");
    }

    public void afiseazaToateCardurile() {
        audit.log("afiseaza_carduri");
        System.out.println("--- Lista Carduri Emise ---");
        var carduri = cardRepository.findAll();
        if (carduri.isEmpty()) {
            System.out.println("Nu exista carduri emise.");
        } else {
            carduri.forEach(System.out::println);
        }
    }
}
