# Proiect PAO - Aplicatie Bancara (Etapa I)

## 1.1 Lista actiunilor / interogarilor posibile in sistem
1. Adaugarea unui client nou in sistem.
2. Deschiderea unui cont curent pentru un client.
3. Deschiderea unui cont de economii pentru un client.
4. Emiterea unui card atasat unui anumit cont bancar.
5. Efectuarea unei depuneri de numerar intr-un cont.
6. Efectuarea unui transfer bancar intre doua conturi (pe baza IBAN-ului).
7. Cautarea unui cont specific folosind IBAN-ul.
8. Afisarea tuturor clientilor bancii, sortati alfabetic dupa nume.
9. Listarea tuturor conturilor detinute de un anumit client.
10. Afisarea istoricului de tranzactii (extrasului de cont) pentru un anumit cont.

## 1.2 Tipurile de obiecte din domeniu (Minim 8)
1. **Utilizator** (Clasa abstracta)
2. **Client** (Extinde Utilizator)
3. **ContBancar** (Clasa abstracta / Interfata de baza)
4. **ContCurent** (Extinde ContBancar)
5. **ContEconomii** (Extinde ContBancar)
6. **Card**
7. **Tranzactie** (Clasa imutabila - inregistreaza detaliile unui transfer)
8. **Banca** (Entitatea care tine evidenta sucursalelor/clientilor)

---

# Proiect PAO - Aplicatie Bancara (Etapa II)

## 2.1 Schema bazei de date
- Fisier `resources/schema.sql` cu 4 tabele: `clienti`, `conturi`, `carduri`, `tranzactii`
- Chei primare pe toate tabelele
- 3 relatii `FOREIGN KEY`: `conturi → clienti`, `carduri → conturi`, `tranzactii` fara FK (sursa/destinatie pot fi externe)
- `DROP TABLE IF EXISTS` la inceput pentru re-rulare curata
- Fisier `resources/db.properties` pentru configurarea conexiunii SQLite

## 2.2 Conexiunea la baza de date
- Clasa `util/DatabaseConnection` implementata ca Singleton
- Citeste configuratia din `db.properties`
- Ruleaza `schema.sql` automat la prima pornire

## 2.3 Interfata generica Repository
```java
public interface Repository<T, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void update(T entity);
    void delete(ID id);
}
```

## 2.4 Repository-uri concrete (CRUD complet pentru 4 entitati)
1. **ClientRepository** — CRUD pentru tabela `clienti`
2. **ContRepository** — CRUD pentru tabela `conturi` (reconstruieste subtipul corect la citire)
3. **CardRepository** — CRUD pentru tabela `carduri`
4. **TranzactieRepository** — CRUD pentru tabela `tranzactii` (`update` interzis — tranzactiile sunt imutabile)

Toate SQL-urile folosesc `PreparedStatement` si `try-with-resources`.

## 2.5 Tranzactie JDBC explicita
- Metoda `BancaService.efectueazaTransfer()` executa atomic:
  - `UPDATE` sold sursa (scade)
  - `UPDATE` sold destinatie (creste)
  - `INSERT` in `tranzactii`
- `commit` la succes, `rollback` la eroare

## 2.6 Interogari SQL cu JOIN (minim 3)
1. **JOIN 1** (`ClientRepository.getClientiCuStatisticiConturi`) — `clienti LEFT JOIN conturi`: numar conturi si sold total per client
2. **JOIN 2** (`CardRepository.getCarduriCuNumeClient`) — `carduri JOIN conturi JOIN clienti`: card cu numele titularului
3. **JOIN 3** (`TranzactieRepository.getTranzactiiCuNumeClienti`) — `tranzactii LEFT JOIN conturi LEFT JOIN clienti` (x2): sursa si destinatie cu nume complete

## 2.7 Serviciu de audit
- Clasa `AuditService` implementata ca Singleton
- Scrie in `audit.csv` in modul append: `nume_actiune,timestamp`
- Metoda `log()` este `synchronized` (thread-safe)
- Apelata din toate cele 10 actiuni definite in Etapa I

