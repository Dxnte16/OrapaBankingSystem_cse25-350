package bank.util;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.TransactionController;
import bank.dao.CustomerDAO;
import bank.model.Account;
import bank.model.Customer;

/** Fills an empty database with 10 sample customers (for the presentation).
 *  Passwords: 001 for the first customer, 002 for the second ... 010 for the tenth. */
public class SampleData {
    private SampleData() { }

    public static void loadIfEmpty() {
        if (!new CustomerDAO().findAll().isEmpty())
            return;

        CustomerController customers = new CustomerController();
        AccountController accounts = new AccountController();
        TransactionController transactions = new TransactionController();

        String[][] people = {
            {"Tshepo", "Mokoena", "Plot 120, Gaborone", "tshepo"},
            {"Naledi", "Kgosi", "Plot 45, Francistown", "naledi"},
            {"Kagiso", "Molefe", "Plot 78, Maun", "kagiso"},
            {"Lesedi", "Seretse", "Plot 9, Palapye", "lesedi"},
            {"Boitumelo", "Tau", "Plot 310, Serowe", "boitumelo"},
            {"Thabo", "Dikgang", "Plot 56, Orapa", "thabo"},
            {"Neo", "Pheko", "Plot 201, Kasane", "neo"},
            {"Mpho", "Sebego", "Plot 33, Lobatse", "mpho"},
            {"Onalenna", "Ramotswa", "Plot 14, Selebi-Phikwe", "onalenna"},
            {"Keabetswe", "Modise", "Plot 88, Jwaneng", "keabetswe"}
        };

        for (int i = 0; i < people.length; i++) {
            String[] p = people[i];
            String password = String.format("%03d", i + 1);   // 001, 002, 003 ...
            Customer c = customers.register(p[0], p[1], p[2], p[3], password, password);

            // everyone gets a savings account
            Account savings = accounts.openAccount(c.getCustomerId(), "SAVINGS", 300 * (i + 1), "", "");
            transactions.deposit(savings.getAccountNumber(), 100, "Gift");

            // every second customer has an investment account
            if (i % 2 == 0) {
                Account investment = accounts.openAccount(c.getCustomerId(), "INVESTMENT", 500 + i * 250, "", "");
                transactions.withdraw(investment.getAccountNumber(), 50);
            }

            // every third customer works, so they have a cheque account
            if (i % 3 == 0) {
                Account cheque = accounts.openAccount(c.getCustomerId(), "CHEQUE", 1500,
                        "Debswana Mining Company", "Orapa");
                transactions.withdraw(cheque.getAccountNumber(), 200);
            }
        }
    }
}
