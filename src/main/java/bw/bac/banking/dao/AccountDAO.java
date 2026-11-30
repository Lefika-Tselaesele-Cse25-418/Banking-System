package bw.bac.banking.dao;

import bw.bac.banking.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AccountDAO {
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void insert(Account a) {
        String sql = "INSERT INTO accounts VALUES (?,?,?,?,?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getType().name());
            ps.setString(3, a.getBranch());
            ps.setDouble(4, a.getBalance());
            ps.setString(5, a.getOwner().getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not save account", e); }
    }

    public void updateBalance(Account a) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            ps.setDouble(1, a.getBalance());
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not update account", e); }
    }

    /** Reads every account (with its transaction history), attaching each to its owner from the map. */
    public List<Account> findAll(Map<String, Customer> customersById) {
        List<Account> list = new ArrayList<>();
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM accounts ORDER BY account_number")) {
            while (rs.next()) {
                String number = rs.getString("account_number");
                Customer owner = customersById.get(rs.getString("customer_id"));
                List<Transaction> history = transactionDAO.findByAccount(number);
                double balance = rs.getDouble("balance");
                String branch = rs.getString("branch");
                switch (AccountType.valueOf(rs.getString("account_type"))) {
                    case SAVINGS:    list.add(new SavingsAccount(number, branch, owner, balance, history)); break;
                    case INVESTMENT: list.add(new InvestmentAccount(number, branch, owner, balance, history)); break;
                    default:         list.add(new ChequeAccount(number, branch, owner, balance, history));
                }
            }
        } catch (SQLException e) { throw new DataAccessException("Could not read accounts", e); }
        return list;
    }

    public void delete(String accountNumber) {
        transactionDAO.deleteByAccount(accountNumber);
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not delete account", e); }
    }
}
