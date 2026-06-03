DROP TABLE IF EXISTS tranzactii;
DROP TABLE IF EXISTS carduri;
DROP TABLE IF EXISTS conturi;
DROP TABLE IF EXISTS clienti;

CREATE TABLE clienti (
    cnp          VARCHAR(20)  PRIMARY KEY,
    numeComplet  VARCHAR(100) NOT NULL,
    adresa       VARCHAR(200),
    numarTelefon VARCHAR(20)
);

CREATE TABLE conturi (
    iban         VARCHAR(34) PRIMARY KEY,
    tip_cont     VARCHAR(30) NOT NULL,
    sold         DOUBLE      NOT NULL DEFAULT 0.0,
    extra_param  DOUBLE,
    cnp_titular  VARCHAR(20) NOT NULL,
    FOREIGN KEY (cnp_titular) REFERENCES clienti(cnp) ON DELETE CASCADE
);

CREATE TABLE carduri (
    numarCard    VARCHAR(20) PRIMARY KEY,
    ibanAtasat   VARCHAR(34) NOT NULL,
    dataExpirare TEXT        NOT NULL,
    FOREIGN KEY (ibanAtasat) REFERENCES conturi(iban) ON DELETE CASCADE
);

CREATE TABLE tranzactii (
    idTranzactie   VARCHAR(50) PRIMARY KEY,
    ibanSursa      VARCHAR(34),
    ibanDestinatie VARCHAR(34),
    suma           DOUBLE NOT NULL,
    dataTimp       TEXT   NOT NULL
);
