package com.pao.project.banca.repository;

import com.pao.project.banca.model.Card;
import com.pao.project.banca.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CardRepository implements Repository<Card, String> {
    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    @Override
    public void save(Card card) {
        String sql = "INSERT INTO carduri (numarCard, ibanAtasat, dataExpirare) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, card.getNumarCard());
            ps.setString(2, card.getIbanAtasat());
            ps.setString(3, card.getDataExpirare().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea cardului: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Card> findById(String numarCard) {
        String sql = "SELECT * FROM carduri WHERE numarCard = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numarCard);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea cardului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Card> findAll() {
        String sql = "SELECT * FROM carduri";
        List<Card> carduri = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                carduri.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea cardurilor: " + e.getMessage(), e);
        }
        return carduri;
    }

    @Override
    public void update(Card card) {
        String sql = "UPDATE carduri SET ibanAtasat = ?, dataExpirare = ? WHERE numarCard = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, card.getIbanAtasat());
            ps.setString(2, card.getDataExpirare().toString());
            ps.setString(3, card.getNumarCard());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea cardului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String numarCard) {
        String sql = "DELETE FROM carduri WHERE numarCard = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numarCard);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea cardului: " + e.getMessage(), e);
        }
    }

    // JOIN 2: carduri cu numele clientului titular
    public List<String> getCarduriCuNumeClient() {
        String sql = "SELECT card.numarCard, card.dataExpirare, cl.numeComplet, cont.iban " +
                     "FROM carduri card " +
                     "JOIN conturi cont ON card.ibanAtasat = cont.iban " +
                     "JOIN clienti cl ON cont.cnp_titular = cl.cnp " +
                     "ORDER BY cl.numeComplet";
        List<String> rezultate = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rezultate.add(String.format("Card: %-20s | Expira: %s | Client: %-25s | Cont: %s",
                        rs.getString("numarCard"),
                        rs.getString("dataExpirare"),
                        rs.getString("numeComplet"),
                        rs.getString("iban")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la interogarea JOIN carduri-clienti: " + e.getMessage(), e);
        }
        return rezultate;
    }

    private Card mapRow(ResultSet rs) throws SQLException {
        return new Card(
                rs.getString("numarCard"),
                rs.getString("ibanAtasat"),
                LocalDate.parse(rs.getString("dataExpirare"))
        );
    }
}
