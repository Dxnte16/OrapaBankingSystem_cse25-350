package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.TransactionDAO;
import bank.exception.BankException;
import bank.model.Account;
import bank.model.Transaction;

import java.util.List;

/** Handles deposits, withdrawals and the transaction history. */
public class TransactionController {
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    // Overloading: deposit with or without a reference
    public double deposit(String accountNumber, double amount) {
        return deposit(accountNumber, amount, "");
    }

    public double deposit(String accountNumber, double amount, String reference) {
        validateInput(amount);
        Account account = findAccount(accountNumber);

        if (reference == null || reference.isBlank())
            account.deposit(amount);
        else
            account.deposit(amount, reference.trim());

        accountDAO.update(account);
        transactionDAO.save(accountNumber, account.getLastTransaction());
        return account.getBalance();
    }

    public double withdraw(String accountNumber, double amount) {
        validateInput(amount);
        Account account = findAccount(accountNumber);

        if (!account.withdraw(amount)) {
            if (account.getAccountType().equals("SAVINGS"))
                throw new BankException("Savings accounts do not allow withdrawals");
            throw new BankException("Insufficient funds");
        }

        accountDAO.update(account);
        transactionDAO.save(accountNumber, account.getLastTransaction());
        return account.getBalance();
    }

    public List<Transaction> getHistory(String accountNumber) {
        findAccount(accountNumber);   // makes sure the account exists
        return transactionDAO.findByAccountNo(accountNumber);
    }

    private void validateInput(double amount) {
        if (amount <= 0)
            throw new BankException("Amount must be greater than zero");
    }

    private Account findAccount(String accountNumber) {
        if (accountNumber == null)
            throw new BankException("Select an account first");
        Account account = accountDAO.findByAccountNo(accountNumber);
        if (account == null)
            throw new BankException("Account not found");
        return account;
    }
}
