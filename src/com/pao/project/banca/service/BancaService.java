package com.pao.project.banca.service;

import com.pao.project.banca.exception.*;
import com.pao.project.banca.model.*;
import com.pao.project.banca.repository.ClientRepository;
import com.pao.project.banca.repository.ContRepository;
import com.pao.project.banca.repository.TranzactieRepository;
import com.pao.project.banca.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class BancaService {
    private static BancaService instance;

    private final ClientRepository clientRepository = new ClientRepository();
    private final ContRepository contRepository = new ContRepository();
    private final TranzactieRepository tranzactieRepository = new TranzactieRepository();
    private final AuditService audit = AuditService.getInstance();

    private BancaService() {}

    public static BancaService getInstance() {
        if (instance == null) instance = new BancaService();
        return instance;
    }

    public void adaugaClient(Client client) {
        clientRepository.save(client);
        audit.log("adauga_client");
    }

    public void deschideCont(ContBancar cont) {
        contRepository.save(cont);
        audit.log("deschide_cont");
    }

    public ContBancar gasesteCont(String iban) {
        audit.log("gaseste_cont");
        return contRepository.findById(iban)
                .orElseThrow(() -> new ContInexistentException("Contul cu IBAN " + iban + " nu a fost gasit!"));
    }

    public void efectueazaDepunere(String iban, double suma) {
        ContBancar cont = contRepository.findById(iban)
                .orElseThrow(() -> new ContInexistentException("Contul cu IBAN " + iban + " nu a fost gasit!"));

        cont.depunere(suma);
        contRepository.update(cont);

        List<Tranzactie> istoric = cont.getIstoricTranzactii();
        tranzactieRepository.save(istoric.get(istoric.size() - 1));

        audit.log("efectueaza_depunere");
        System.out.println("S-au depus " + suma + " RON in contul " + iban + ". Noul sold: " + cont.getSold());
    }

    public void efectueazaTransfer(String ibanSursa, String ibanDestinatie, double suma) throws Exception {
        ContBancar sursa = contRepository.findById(ibanSursa)
                .orElseThrow(() -> new ContInexistentException("Contul sursa nu a fost gasit!"));
        contRepository.findById(ibanDestinatie)
                .orElseThrow(() -> new ContInexistentException("Contul destinatie nu a fost gasit!"));

        if (sursa.getSold() < suma) {
            throw new FonduriInsuficienteException("Transfer esuat: sold insuficient!");
        }

        Connection conn = DatabaseConnection.getInstance().getConnection();
        conn.setAutoCommit(false);
        try {
            String sqlScade = "UPDATE conturi SET sold = sold - ? WHERE iban = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlScade)) {
                ps.setDouble(1, suma);
                ps.setString(2, ibanSursa);
                ps.executeUpdate();
            }

            String sqlAdauga = "UPDATE conturi SET sold = sold + ? WHERE iban = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlAdauga)) {
                ps.setDouble(1, suma);
                ps.setString(2, ibanDestinatie);
                ps.executeUpdate();
            }

            String idTranzactie = "TRF-" + System.currentTimeMillis();
            String sqlTranzactie = "INSERT INTO tranzactii (idTranzactie, ibanSursa, ibanDestinatie, suma, dataTimp) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlTranzactie)) {
                ps.setString(1, idTranzactie);
                ps.setString(2, ibanSursa);
                ps.setString(3, ibanDestinatie);
                ps.setDouble(4, suma);
                ps.setString(5, LocalDateTime.now().toString());
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Transfer realizat cu succes: " + suma + " RON");
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

        audit.log("efectueaza_transfer");
    }

    public void afiseazaTotiClientii() {
        audit.log("afiseaza_clienti");
        System.out.println("--- Lista Clienti (Sortati alfabetic) ---");
        for (Client c : clientRepository.findAll()) {
            System.out.println(c);
        }
    }

    public List<ContBancar> getConturiClient(String cnp) {
        audit.log("lista_conturi_client");
        return contRepository.findByCnpTitular(cnp);
    }

    public void inchideCont(String iban) {
        if (contRepository.findById(iban).isEmpty()) {
            throw new ContInexistentException("Eroare la stergere: Contul cu IBAN " + iban + " nu exista!");
        }
        contRepository.delete(iban);
        audit.log("inchide_cont");
        System.out.println("Contul " + iban + " a fost inchis si sters din sistem cu succes.");
    }

    public void stergeClient(String cnp) {
        if (clientRepository.findById(cnp).isEmpty()) {
            System.out.println("Eroare la stergere: Clientul cu CNP " + cnp + " nu a fost gasit!");
            return;
        }
        clientRepository.delete(cnp);
        audit.log("sterge_client");
        System.out.println("Clientul cu CNP " + cnp + " a fost sters din sistem.");
    }

    public List<Tranzactie> getIstoricTranzactii(String iban) {
        audit.log("afiseaza_istoric_tranzactii");
        return tranzactieRepository.findByIban(iban);
    }
}
