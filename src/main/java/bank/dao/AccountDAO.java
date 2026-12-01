package bank.dao;

import bank.exception.BankException;
import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the accounts table. */
public class AccountDAO {
    private CustomerDAO customerDAO = new CustomerDAO();

    // Create
    public void save(Account a) {
        String companyName = null;
        String companyAddress = null;
        if (a instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) a;
            companyName = cheque.getCompanyName();
            companyAddress = cheque.getCompanyAddress();
        }

        String sql = "INSERT INTO accounts (account_number, account_type, branch, balance, "
                + "company_name, company_address, customer_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getAccountType());
            ps.setString(3, a.getBranch());
            ps.setDouble(4, a.getBalance());
            ps.setString(5, companyName);
            ps.setString(6, companyAddress);
            ps.setInt(7, a.getOwner().getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not save the account", e);
        }
    }

    // Read
    public Account findByAccountNo(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buildAccount(rs) : null;
            }
        } catch (SQLException e) {
            throw new BankException("Could not read the account", e);
        }
    }

    public List<Account> findByCustomerId(int customerId) {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(buildAccount(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new BankException("Could not read the accounts", e);
        }
    }

    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY account_number";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(buildAccount(rs));
            return list;
        } catch (SQLException e) {
            throw new BankException("Could not read the accounts", e);
        }
    }

    public boolean exists(String accountNumber) {
        String sql = "SELECT account_number FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BankException("Could not check the account number", e);
        }
    }

    // Update (only the balance changes after an account is opened)
    public void update(Account a) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, a.getBalance());
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not update the account", e);
        }
    }

    // Delete (its transactions are removed by ON DELETE CASCADE)
    public void delete(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not delete the account", e);
        }
    }

    /** Turns one database row into the correct type of Account object. */
    private Account buildAccount(ResultSet rs) throws SQLException {
        String number = rs.getString("account_number");
        String type = rs.getString("account_type");
        String branch = rs.getString("branch");
        double balance = rs.getDouble("balance");
        Customer owner = customerDAO.findById(rs.getInt("customer_id"));

        if (type.equals("SAVINGS")) {
            Account savings = new SavingsAccount(number, branch, owner);
            savings.loadBalance(balance);
            return savings;
        } else if (type.equals("INVESTMENT")) {
            return new InvestmentAccount(number, branch, owner, balance, true);
        } else {
            Account cheque = new ChequeAccount(number, branch, owner,
                    rs.getString("company_name"), rs.getString("company_address"));
            cheque.loadBalance(balance);
            return cheque;
        }
    }
}
