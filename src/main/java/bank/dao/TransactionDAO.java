package bank.dao;

import bank.exception.BankException;
import bank.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Create, read and delete operations for the transactions table.
 *  A transaction is a record of something that happened, so it is never updated. */
public class TransactionDAO {

    // Create
    public void save(String accountNumber, Transaction t) {
        String sql = "INSERT INTO transactions (account_number, type, amount, trans_date, reference) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, t.getType());
            ps.setDouble(3, t.getAmount());
            ps.setTimestamp(4, new Timestamp(t.getDate().getTime()));
            ps.setString(5, t.getReference());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not save the transaction", e);
        }
    }

    // Read (newest first)
    public List<Transaction> findByAccountNo(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? "
                + "ORDER BY trans_date DESC, transaction_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getInt("transaction_id"), rs.getString("type"),
                            rs.getDouble("amount"), new java.util.Date(rs.getTimestamp("trans_date").getTime()),
                            rs.getString("reference")));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new BankException("Could not read the transactions", e);
        }
    }

    // Delete
    public void deleteByAccount(String accountNumber) {
        String sql = "DELETE FROM transactions WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not delete the transactions", e);
        }
    }
}
