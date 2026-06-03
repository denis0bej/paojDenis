package com.pao.project.banca.repository;

import com.pao.project.banca.model.Tranzactie;
import com.pao.project.banca.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TranzactieRepository implements Repository<Tranzactie, String> {
    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    @Override
    public void save(Tranzactie t) {
        String sql = "INSERT INTO tranzactii (idTranzactie, ibanSursa, ibanDestinatie, suma, dataTimp) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getIdTranzactie());
            ps.setString(2, t.getIbanSursa());
            ps.setString(3, t.getIbanDestinatie());
            ps.setDouble(4, t.getSuma());
            ps.setString(5, t.getDataTimp().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea tranzactiei: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Tranzactie> findById(String id) {
        String sql = "SELECT * FROM tranzactii WHERE idTranzactie = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea tranzactiei: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Tranzactie> findAll() {
        String sql = "SELECT * FROM tranzactii ORDER BY dataTimp";
        List<Tranzactie> tranzactii = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tranzactii.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea tranzactiilor: " + e.getMessage(), e);
        }
        return tranzactii;
    }

    @Override
    public void update(Tranzactie tranzactie) {
        throw new UnsupportedOperationException("Tranzactiile sunt imutabile si nu pot fi modificate.");
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM tranzactii WHERE idTranzactie = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea tranzactiei: " + e.getMessage(), e);
        }
    }

    public List<Tranzactie> findByIban(String iban) {
        String sql = "SELECT * FROM tranzactii WHERE ibanSursa = ? OR ibanDestinatie = ? ORDER BY dataTimp";
        List<Tranzactie> tranzactii = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, iban);
            ps.setString(2, iban);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tranzactii.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea tranzactiilor: " + e.getMessage(), e);
        }
        return tranzactii;
    }

    // JOIN 3: tranzactii cu numele clientilor sursa si destinatie
    public List<String> getTranzactiiCuNumeClienti() {
        String sql = "SELECT t.idTranzactie, t.ibanSursa, t.ibanDestinatie, t.suma, t.dataTimp, " +
                     "cs.numeComplet AS numeSursa, cd.numeComplet AS numeDestinatie " +
                     "FROM tranzactii t " +
                     "LEFT JOIN conturi cS ON t.ibanSursa      = cS.iban " +
                     "LEFT JOIN clienti cs ON cS.cnp_titular   = cs.cnp " +
                     "LEFT JOIN conturi cD ON t.ibanDestinatie = cD.iban " +
                     "LEFT JOIN clienti cd ON cD.cnp_titular   = cd.cnp " +
                     "ORDER BY t.dataTimp";
        List<String> rezultate = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String ibanSursa = rs.getString("ibanSursa");
                String ibanDest  = rs.getString("ibanDestinatie");
                String sursa = rs.getString("numeSursa") != null ? rs.getString("numeSursa") : (ibanSursa != null ? ibanSursa : "EXTERN");
                String dest  = rs.getString("numeDestinatie") != null ? rs.getString("numeDestinatie") : (ibanDest != null ? ibanDest : "EXTERN");
                rezultate.add(String.format("ID: %-18s | Suma: %8.2f RON | De la: %-20s | Catre: %-20s | Data: %s",
                        rs.getString("idTranzactie"),
                        rs.getDouble("suma"),
                        sursa, dest,
                        rs.getString("dataTimp")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la interogarea JOIN tranzactii-clienti: " + e.getMessage(), e);
        }
        return rezultate;
    }

    private Tranzactie mapRow(ResultSet rs) throws SQLException {
        return new Tranzactie(
                rs.getString("idTranzactie"),
                rs.getString("ibanSursa"),
                rs.getString("ibanDestinatie"),
                rs.getDouble("suma"),
                LocalDateTime.parse(rs.getString("dataTimp"))
        );
    }
}
