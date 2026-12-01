package bank.view;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.exception.BankException;
import bank.model.Account;
import bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Main screen: a striped table of the customer's accounts. The menu is the sidebar. */
public class DashboardView {
    private final Parent root;
    private final ObservableList<Account> data = FXCollections.observableArrayList();
    private final TableView<Account> table;
    private final Label total = new Label();
    private final Label message = Ui.message();
    private final Customer customer;
    private final AccountController accountController;
    private final Navigator nav;

    public DashboardView(LoginController loginController, AccountController accountController, Navigator nav) {
        this.customer = loginController.getCurrentCustomer();
        this.accountController = accountController;
        this.nav = nav;

        Label title = Ui.title("My Accounts");
        Label who = Ui.hint(customer.getFirstName() + " " + customer.getSurname() + ", " + customer.getAddress());
        total.getStyleClass().add("total");

        // search box: filters the table while the customer types
        TextField search = Ui.field("Search by account number or type");
        search.setMaxWidth(400);
        FilteredList<Account> filtered = new FilteredList<>(data, a -> true);
        search.textProperty().addListener((obs, oldText, text) -> filtered.setPredicate(a -> matches(a, text)));

        // striped table
        table = new TableView<>(filtered);
        TableColumn<Account, String> number = Ui.column("Account Number", a -> a.getAccountNumber(), false);
        TableColumn<Account, String> type = Ui.column("Type", a -> a.getAccountType(), false);
        TableColumn<Account, String> branch = Ui.column("Branch", a -> a.getBranch(), false);
        TableColumn<Account, String> balance = Ui.column("Balance", a -> Ui.money(a.getBalance()), true);
        table.getColumns().add(number);
        table.getColumns().add(type);
        table.getColumns().add(branch);
        table.getColumns().add(balance);
        Ui.columnWidths(table, 0.24, 0.22, 0.24, 0.24);
        table.setPlaceholder(new Label("No accounts to show. Use 'Open Account' in the menu."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // remember the selected row, the sidebar Deposit / Withdraw / History buttons use it
        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldAccount, a) -> nav.setSelectedAccount(a == null ? null : a.getAccountNumber()));

        Button interest = Ui.secondary("Pay Monthly Interest");
        interest.setOnAction(e -> {
            try {
                int paid = accountController.payMonthlyInterest();
                reload();
                Ui.success(message, "Monthly interest paid to " + paid + " account(s).");
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });

        Label hint = Ui.hint("Click a row to select an account, then use Deposit, Withdraw or History in the menu.");

        reload();
        root = Ui.sidebar(nav, "accounts", title, who, total, search, table, hint, interest, message);
    }

    /** Reads the accounts again (used at the start and after changes). */
    private void reload() {
        try {
            data.setAll(accountController.getAccounts(customer.getCustomerId()));
            total.setText("Total balance: "
                    + Ui.money(accountController.getTotalBalance(customer.getCustomerId())));
            for (Account a : data) {
                if (a.getAccountNumber().equals(nav.getSelectedAccount()))
                    table.getSelectionModel().select(a);
            }
        } catch (BankException ex) {
            Ui.error(message, ex.getMessage());
        }
    }

    private static boolean matches(Account a, String text) {
        if (text == null || text.isBlank())
            return true;
        String t = text.trim().toLowerCase();
        return a.getAccountNumber().toLowerCase().contains(t)
                || a.getAccountType().toLowerCase().contains(t);
    }

    public Parent getRoot() { return root; }
}
