package com.pao.project.banca.repository;

import com.pao.project.banca.model.*;
import com.pao.project.banca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContRepository implements Repository<ContBancar, String> {
    private final Connection conn = DatabaseConnection.getInstance().getConnection();
    private final ClientRepository clientRepository = new ClientRepository();

    @Override
    public void save(ContBancar cont) {
        String sql = "INSERT INTO conturi (iban, tip_cont, sold, extra_param, cnp_titular) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cont.getIban());
            ps.setString(2, cont.getTipCont());
            ps.setDouble(3, cont.getSold());
            Double extraParam = getExtraParam(cont);
            if (extraParam != null) {
                ps.setDouble(4, extraParam);
            } else {
                ps.setNull(4, Types.DOUBLE);
            }
            ps.setString(5, cont.getTitular().getCnp());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea contului: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ContBancar> findById(String iban) {
        String sql = "SELECT * FROM conturi WHERE iban = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, iban);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea contului: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<ContBancar> findAll() {
        String sql = "SELECT * FROM conturi";
        List<ContBancar> conturi = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conturi.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea conturilor: " + e.getMessage(), e);
        }
        return conturi;
    }

    @Override
    public void update(ContBancar cont) {
        String sql = "UPDATE conturi SET sold = ?, extra_param = ? WHERE iban = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, cont.getSold());
            Double extraParam = getExtraParam(cont);
            if (extraParam != null) {
                ps.setDouble(2, extraParam);
            } else {
                ps.setNull(2, Types.DOUBLE);
            }
            ps.setString(3, cont.getIban());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea contului: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String iban) {
        String sql = "DELETE FROM conturi WHERE iban = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, iban);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea contului: " + e.getMessage(), e);
        }
    }

    public List<ContBancar> findByCnpTitular(String cnp) {
        String sql = "SELECT * FROM conturi WHERE cnp_titular = ?";
        List<ContBancar> conturi = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnp);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    conturi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea conturilor dupa client: " + e.getMessage(), e);
        }
        return conturi;
    }

    private ContBancar mapRow(ResultSet rs) throws SQLException {
        String iban = rs.getString("iban");
        String tipCont = rs.getString("tip_cont");
        double sold = rs.getDouble("sold");
        double extraParam = rs.getDouble("extra_param");
        String cnpTitular = rs.getString("cnp_titular");

        Client titular = clientRepository.findById(cnpTitular)
                .orElseThrow(() -> new RuntimeException("Client negasit pentru contul: " + iban));

        ContBancar cont;
        switch (tipCont) {
            case "CONT_CURENT":
                cont = new ContCurent(iban, titular, extraParam);
                break;
            case "CONT_CURENT_PREMIUM":
                cont = new ContCurentPremium(iban, titular);
                break;
            case "CONT_ECONOMII":
                cont = new ContEconomii(iban, titular, extraParam);
                break;
            default:
                throw new RuntimeException("Tip cont necunoscut: " + tipCont);
        }
        cont.setSold(sold);
        return cont;
    }

    private Double getExtraParam(ContBancar cont) {
        if (cont instanceof ContEconomii) {
            return ((ContEconomii) cont).getRataDobanda();
        }
        if (cont instanceof ContCurentPremium) {
            return null;
        }
        if (cont instanceof ContCurent) {
            return ((ContCurent) cont).getLimitaOverdraft();
        }
        return null;
    }
}
