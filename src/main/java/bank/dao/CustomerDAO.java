package bank.dao;

import bank.exception.BankException;
import bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the customers table. */
public class CustomerDAO {

    // Create
    public Customer save(Customer c) {
        String sql = "INSERT INTO customers (first_name, surname, address, username, password_hash) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getUsername());
            ps.setString(5, c.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    c.setCustomerId(keys.getInt(1));
            }
            return c;
        } catch (SQLException e) {
            throw new BankException("Could not save the customer", e);
        }
    }

    // Read
    public Customer findById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buildCustomer(rs) : null;
            }
        } catch (SQLException e) {
            throw new BankException("Could not read the customer", e);
        }
    }

    public Customer findByUsername(String username) {
        String sql = "SELECT * FROM customers WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buildCustomer(rs) : null;
            }
        } catch (SQLException e) {
            throw new BankException("Could not read the customer", e);
        }
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY customer_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(buildCustomer(rs));
            return list;
        } catch (SQLException e) {
            throw new BankException("Could not read the customers", e);
        }
    }

    // Update
    public void update(Customer c) {
        String sql = "UPDATE customers SET first_name = ?, surname = ?, address = ?, "
                + "password_hash = ? WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getPasswordHash());
            ps.setInt(5, c.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not update the customer", e);
        }
    }

    // Delete (the customer's accounts and transactions are removed by ON DELETE CASCADE)
    public void delete(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not delete the customer", e);
        }
    }

    private Customer buildCustomer(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("customer_id"), rs.getString("first_name"),
                rs.getString("surname"), rs.getString("address"),
                rs.getString("username"), rs.getString("password_hash"));
    }
}
