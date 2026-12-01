package bank;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.controller.TransactionController;
import bank.dao.AccountDAO;
import bank.dao.DBConnection;
import bank.exception.BankException;
import bank.model.Account;
import bank.model.Customer;
import bank.model.Transaction;

import java.util.List;

/**
 * Integration test: follows the same steps a user takes in the GUI
 * (register -> log in -> open accounts -> deposit -> withdraw -> interest -> history).
 * Each step goes Controller -> Model -> DAO -> database, and is then checked in the database.
 * It uses a temporary in-memory database, so your real data is not touched.
 */
public class IntegrationTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        DBConnection.setUrl("jdbc:h2:mem:integrationtest;DB_CLOSE_DELAY=-1");
        DBConnection.createTables();

        CustomerController customerController = new CustomerController();
        LoginController loginController = new LoginController();
        AccountController accountController = new AccountController();
        TransactionController transactionController = new TransactionController();
        AccountDAO accountDAO = new AccountDAO();

        // 1. Register and log in
        Customer customer = customerController.register("Test", "Customer", "Plot 1, Gaborone",
                "testuser", "secret1", "secret1");
        check("Customer is saved with an id", customer.getCustomerId() > 0);
        checkError("Duplicate username is rejected", () ->
                customerController.register("Other", "Person", "Plot 2", "testuser", "secret1", "secret1"));
        checkError("Wrong password is rejected", () -> loginController.login("testuser", "wrong"));
        loginController.login("testuser", "secret1");
        check("Correct password logs in", loginController.isLoggedIn());
        int id = loginController.getCurrentCustomer().getCustomerId();

        // 2. Open the three account types
        checkError("Investment account below BWP500 is rejected", () ->
                accountController.openAccount(id, "INVESTMENT", 100, "", ""));
        checkError("Cheque account without employer is rejected", () ->
                accountController.openAccount(id, "CHEQUE", 0, "", ""));
        Account savings = accountController.openAccount(id, "SAVINGS", 1000, "", "");
        Account investment = accountController.openAccount(id, "INVESTMENT", 500, "", "");
        Account cheque = accountController.openAccount(id, "CHEQUE", 0, "Test Company", "Orapa");
        check("Customer holds 3 accounts in the database", accountController.getAccounts(id).size() == 3);

        // 3. Deposits
        double balance = transactionController.deposit(savings.getAccountNumber(), 250, "Birthday money");
        check("Deposit updates the balance (1250)", same(balance, 1250));
        check("Deposit is stored in the database",
                same(accountDAO.findByAccountNo(savings.getAccountNumber()).getBalance(), 1250));
        checkError("Deposit of 0 is rejected", () -> transactionController.deposit(savings.getAccountNumber(), 0));
        transactionController.deposit(cheque.getAccountNumber(), 3000);

        // 4. Withdrawals
        checkError("Savings withdrawal is rejected", () ->
                transactionController.withdraw(savings.getAccountNumber(), 10));
        balance = transactionController.withdraw(investment.getAccountNumber(), 100);
        check("Investment withdrawal works (400)", same(balance, 400));
        checkError("Withdrawing more than the balance is rejected", () ->
                transactionController.withdraw(investment.getAccountNumber(), 5000));
        balance = transactionController.withdraw(cheque.getAccountNumber(), 500);
        check("Cheque withdrawal works (2500)", same(balance, 2500));

        // 5. Monthly interest: savings 0.05%, investment 5%, cheque none
        int paid = accountController.payMonthlyInterest();
        check("Interest paid to 2 accounts", paid == 2);
        check("Savings interest is 0.05% (1250 -> 1250.63)",
                same(accountDAO.findByAccountNo(savings.getAccountNumber()).getBalance(), 1250.63));
        check("Investment interest is 5% (400 -> 420)",
                same(accountDAO.findByAccountNo(investment.getAccountNumber()).getBalance(), 420));
        check("Cheque account gets no interest",
                same(accountDAO.findByAccountNo(cheque.getAccountNumber()).getBalance(), 2500));

        // 6. Transaction history
        List<Transaction> history = transactionController.getHistory(savings.getAccountNumber());
        check("Savings history has 3 transactions (opening, deposit, interest)", history.size() == 3);
        check("Newest transaction is the interest", history.get(0).getType().equals("INTEREST"));

        // 7. Log out
        loginController.logout();
        check("Logout clears the current customer", !loginController.isLoggedIn());

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0)
            System.exit(1);
    }

    private static boolean same(double a, double b) {
        return Math.abs(a - b) < 0.005;
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    /** The step must throw a BankException to pass. */
    private static void checkError(String name, Runnable step) {
        try {
            step.run();
            check(name, false);
        } catch (BankException e) {
            check(name, true);
        }
    }
}
