package bw.bac.banking.dao;

import bw.bac.banking.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public void insert(Customer c) {
        String sql = "INSERT INTO customers VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getAddress());
            ps.setString(5, c.getUsername());
            ps.setString(6, c.getPasswordHash());
            ps.setString(7, c.getEmployerName());
            ps.setString(8, c.getEmployerAddress());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not save customer", e); }
    }

    public Customer findById(String id) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DataAccessException("Could not read customer", e); }
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new DataAccessException("Could not read customers", e); }
        return list;
    }

    public void update(Customer c) {
        String sql = "UPDATE customers SET address = ?, employer_name = ?, employer_address = ? WHERE customer_id = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getAddress());
            ps.setString(2, c.getEmployerName());
            ps.setString(3, c.getEmployerAddress());
            ps.setString(4, c.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not update customer", e); }
    }

    public void delete(String id) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException("Could not delete customer", e); }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return Customer.restore(rs.getString("customer_id"), rs.getString("first_name"), rs.getString("surname"),
                rs.getString("address"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("employer_name"), rs.getString("employer_address"));
    }
}
