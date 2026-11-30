package bw.bac.banking.dao;

import bw.bac.banking.model.Transaction;
import bw.bac.banking.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void insert(String accountNumber, Transaction t) {
        String sql = "INSERT INTO transactions (account_number, tx_type, amount, balance_after, description, tx_time) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, t.getType().name());
            ps.setDouble(3, t.getAmount());
            ps.setDouble(4, t.getBalanceAfter());
            ps.setString(5, t.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(t.getTimestamp()));
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not save transaction", e); }
    }

    public List<Transaction> findByAccount(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM transactions WHERE account_number = ? ORDER BY id")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(new Transaction(TransactionType.valueOf(rs.getString("tx_type")), rs.getDouble("amount"),
                            rs.getDouble("balance_after"), rs.getString("description"),
                            rs.getTimestamp("tx_time").toLocalDateTime()));
            }
        } catch (SQLException e) { throw new DataAccessException("Could not read transactions", e); }
        return list;
    }

    public void deleteByAccount(String accountNumber) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM transactions WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not delete transactions", e); }
    }
}
