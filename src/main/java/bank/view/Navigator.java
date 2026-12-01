package bank.view;

import bank.controller.AccountController;
import bank.controller.AdminController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.controller.TransactionController;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;

/** Decides which screen is shown. Views only talk to controllers, never to the model or database. */
public class Navigator {
    private final Scene scene;
    private final AdminController adminController = new AdminController();
    private final LoginController loginController;
    private final CustomerController customerController;
    private final AccountController accountController;
    private final TransactionController transactionController;
    private String selectedAccount;   // account picked in a table or list, used by the sidebar buttons

    public Navigator(Stage stage, LoginController loginController, CustomerController customerController,
                     AccountController accountController, TransactionController transactionController) {
        this.loginController = loginController;
        this.customerController = customerController;
        this.accountController = accountController;
        this.transactionController = transactionController;

        scene = new Scene(new VBox(), 1000, 700);
        File css = new File("styles/app.css");   // all colours are in this one file
        if (css.exists())
            scene.getStylesheets().add(css.toURI().toString());
        else
            System.out.println("styles/app.css not found. Open the INNER OrapaBankingSystem folder in VS Code.");

        stage.setTitle("ORAPA BANK");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setScene(scene);
    }

    public String getSelectedAccount() { return selectedAccount; }

    public void setSelectedAccount(String accountNumber) { selectedAccount = accountNumber; }

    private void show(Parent root) {
        scene.setRoot(root);
    }

    public void showLogin() {
        show(new LoginView(loginController, this).getRoot());
    }

    public void showAdminLogin() {
        show(new AdminLoginView(adminController, this).getRoot());
    }

    public void showAdminDashboard() {
        show(new AdminDashboardView(adminController, this).getRoot());
    }

    public void showRegister() {
        show(new RegisterView(customerController, this).getRoot());
    }

    public void showDashboard() {
        show(new DashboardView(loginController, accountController, this).getRoot());
    }

    public void showOpenAccount() {
        show(new OpenAccountView(loginController, accountController, this).getRoot());
    }

    /** type is "DEPOSIT" or "WITHDRAW"; accountNumber can be null if no card was selected. */
    public void showTransaction(String type, String accountNumber) {
        show(new TransactionView(type, accountNumber, loginController, accountController,
                transactionController, this).getRoot());
    }

    public void showHistory(String accountNumber) {
        show(new HistoryView(accountNumber, loginController, accountController,
                transactionController, this).getRoot());
    }

    public void logout() {
        selectedAccount = null;
        loginController.logout();
        showLogin();
    }
}
