package com.pao.project.banca.model;

public class ContEconomii extends ContBancar {
    private double rataDobanda; // De exemplu, 0.05 pentru o dobanda de 5%

    public ContEconomii(String iban, Client titular, double rataDobanda) {
        super(iban, titular);
        this.rataDobanda = rataDobanda;
    }

    @Override
    public String getTipCont() {
        return "CONT_ECONOMII";
    }

    // Metoda specifica doar contului de economii
    public void adaugaDobanda() {
        if (sold > 0) {
            double valoareDobanda = this.sold * rataDobanda;
            // Ne folosim de metoda deja implementata in clasa de baza ContBancar
            this.depunere(valoareDobanda);
            System.out.println("Dobanda adaugata: " + valoareDobanda + " pentru contul " + iban);
        }
    }

    // Getteri si setteri specifici
    public double getRataDobanda() {
        return rataDobanda;
    }

    public void setRataDobanda(double rataDobanda) {
        this.rataDobanda = rataDobanda;
    }
}