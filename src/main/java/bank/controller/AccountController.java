package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.TransactionDAO;
import bank.exception.BankException;
import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InterestBearing;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;

import java.util.List;
import java.util.Random;

/** Handles opening accounts, listing accounts and paying monthly interest. */
public class AccountController {
    private static final String BRANCH = "Main Branch";
    private static final int MAX_ATTEMPTS = 3;   // same limit as the Pay Interest state diagram

    private AccountDAO accountDAO = new AccountDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private Random random = new Random();

    public List<Account> getAccounts(int customerId) {
        return accountDAO.findByCustomerId(customerId);
    }

    public double getTotalBalance(int customerId) {
        double total = 0;
        for (Account a : accountDAO.findByCustomerId(customerId))
            total += a.getBalance();
        return total;
    }

    public Account openAccount(int customerId, String type, double openingDeposit,
                               String companyName, String companyAddress) {
        if (type == null)
            throw new BankException("Select an account type");
        Customer customer = customerDAO.findById(customerId);
        if (customer == null)
            throw new BankException("Customer not found");

        String number = newAccountNumber(type);
        Account account;
        try {
            if (type.equals("SAVINGS")) {
                account = new SavingsAccount(number, BRANCH, customer);
                if (openingDeposit > 0)
                    account.deposit(openingDeposit, "Opening deposit");
            } else if (type.equals("INVESTMENT")) {
                account = new InvestmentAccount(number, BRANCH, customer, openingDeposit);
            } else if (type.equals("CHEQUE")) {
                account = new ChequeAccount(number, BRANCH, customer, companyName, companyAddress);
                if (openingDeposit > 0)
                    account.deposit(openingDeposit, "Opening deposit");
            } else {
                throw new BankException("Unknown account type");
            }
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage());
        }

        accountDAO.save(account);
        for (Transaction t : account.getTransactions())
            transactionDAO.save(number, t);
        return account;
    }

    /** Pays interest to every Savings and Investment account. Returns how many were paid. */
    public int payMonthlyInterest() {
        int paid = 0;
        for (Account account : accountDAO.findAll()) {
            // polymorphism: only accounts that implement InterestBearing earn interest
            if (!(account instanceof InterestBearing))
                continue;

            double interest = ((InterestBearing) account).calculateMonthlyInterest();
            interest = Math.round(interest * 100) / 100.0;
            if (interest <= 0)
                continue;

            account.creditInterest(interest);
            int attempts = 0;
            boolean saved = false;
            while (!saved && attempts < MAX_ATTEMPTS) {
                try {
                    accountDAO.update(account);
                    transactionDAO.save(account.getAccountNumber(), account.getLastTransaction());
                    saved = true;
                } catch (BankException e) {
                    attempts++;
                }
            }
            if (!saved)
                throw new BankException("Interest could not be saved for account " + account.getAccountNumber());
            paid++;
        }
        return paid;
    }

    private String newAccountNumber(String type) {
        String prefix = type.substring(0, 3);   // SAV, INV or CHE
        String number;
        do {
            number = prefix + (100000 + random.nextInt(900000));
        } while (accountDAO.exists(number));
        return number;
    }
}
