package bank.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private int customerId;
    private String firstName;
    private String surname;
    private String address;
    private String username;
    private String passwordHash;
    private List<Account> accounts = new ArrayList<>();

    public Customer(int customerId, String firstName, String surname,
                    String address, String username, String passwordHash) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Validates the customer's details before they are stored. */
    public void register() {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank())
            throw new IllegalArgumentException("First name and surname are required");
        if (address == null || address.isBlank())
            throw new IllegalArgumentException("Address is required");
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username is required");
    }

    public boolean authenticate(String password) {
        return password != null && passwordHash != null && passwordHash.equals(hash(password));
    }

    public static String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void addAccount(Account account) {
        if (!accounts.contains(account)) accounts.add(account);
    }

    public List<Account> getAccounts() { return accounts; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}