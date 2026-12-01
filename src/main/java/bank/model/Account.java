package bank.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private String accountNumber;
    private double balance;
    private String branch;
    private Customer owner;
    private List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, String branch, Customer owner) {
        if (owner == null)
            throw new IllegalArgumentException("An account must belong to a customer");
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.owner = owner;
        owner.addAccount(this);
    }

    // Overloading: two versions of deposit()
    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    public void deposit(double amount, String reference) {
        if (amount <= 0)
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, reference));
    }

    // Abstraction: each account type decides its own withdrawal rule
    public abstract boolean withdraw(double amount);

    public abstract String getAccountType();

    protected boolean debit(double amount, String reference) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        transactions.add(new Transaction("WITHDRAWAL", amount, reference));
        return true;
    }

    /** Adds monthly interest to the balance and records it as an INTEREST transaction. */
    public void creditInterest(double amount) {
        if (amount <= 0)
            return;
        balance += amount;
        transactions.add(new Transaction("INTEREST", amount, "Monthly interest"));
    }

    /** Used by the DAO when an existing account is loaded from the database. */
    public void loadBalance(double balance) { this.balance = balance; }

    public double getBalance() { return balance; }
    public String getAccountNumber() { return accountNumber; }
    public String getBranch() { return branch; }
    public Customer getOwner() { return owner; }
    public List<Transaction> getTransactions() { return transactions; }

    public Transaction getLastTransaction() {
        return transactions.isEmpty() ? null : transactions.get(transactions.size() - 1);
    }

    @Override
    public String toString() {
        return getAccountType() + " " + accountNumber + " | BWP " + String.format("%.2f", balance);
    }
}