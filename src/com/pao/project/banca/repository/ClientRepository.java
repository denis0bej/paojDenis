package com.pao.project.banca.repository;

import com.pao.project.banca.model.Client;
import com.pao.project.banca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements Repository<Client, String> {
    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    @Override
    public void save(Client client) {
        String sql = "INSERT INTO clienti (cnp, numeComplet, adresa, numarTelefon) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getCnp());
            ps.setString(2, client.getNumeComplet());
            ps.setString(3, client.getAdresa());
            ps.setString(4, client.getNumarTelefon());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea clientului: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Client> findById(String cnp) {
        String sql = "SELECT * FROM clienti WHERE cnp = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnp);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea clientului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() {
        String sql = "SELECT * FROM clienti ORDER BY numeComplet";
        List<Client> clienti = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clienti.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea clientilor: " + e.getMessage(), e);
        }
        return clienti;
    }

    @Override
    public void update(Client client) {
        String sql = "UPDATE clienti SET numeComplet = ?, adresa = ?, numarTelefon = ? WHERE cnp = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getNumeComplet());
            ps.setString(2, client.getAdresa());
            ps.setString(3, client.getNumarTelefon());
            ps.setString(4, client.getCnp());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea clientului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String cnp) {
        String sql = "DELETE FROM clienti WHERE cnp = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnp);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea clientului: " + e.getMessage(), e);
        }
    }

    // JOIN 1: clienti cu numar de conturi si sold total
    public List<String> getClientiCuStatisticiConturi() {
        String sql = "SELECT c.cnp, c.numeComplet, COUNT(cont.iban) AS nr_conturi, " +
                     "COALESCE(SUM(cont.sold), 0) AS sold_total " +
                     "FROM clienti c " +
                     "LEFT JOIN conturi cont ON c.cnp = cont.cnp_titular " +
                     "GROUP BY c.cnp, c.numeComplet " +
                     "ORDER BY c.numeComplet";
        List<String> rezultate = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rezultate.add(String.format("Client: %-25s | Conturi: %d | Sold total: %.2f RON",
                        rs.getString("numeComplet"),
                        rs.getInt("nr_conturi"),
                        rs.getDouble("sold_total")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la interogarea JOIN clienti-conturi: " + e.getMessage(), e);
        }
        return rezultate;
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
                rs.getString("cnp"),
                rs.getString("numeComplet"),
                rs.getString("adresa"),
                rs.getString("numarTelefon")
        );
    }
}
