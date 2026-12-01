package bank.view;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.controller.TransactionController;
import bank.exception.BankException;
import bank.model.Account;
import bank.model.Transaction;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** View Transaction History screen. */
public class HistoryView {
    private final Parent root;

    public HistoryView(String preselect, LoginController loginController, AccountController accountController,
                       TransactionController transactionController, Navigator nav) {
        List<Account> list = accountController.getAccounts(loginController.getCurrentCustomer().getCustomerId());
        ComboBox<Account> accounts = Ui.combo("Select an account");
        accounts.setItems(FXCollections.observableArrayList(list));
        accounts.setMaxWidth(400);

        // search box: filters the table by type or reference
        ObservableList<Transaction> data = FXCollections.observableArrayList();
        FilteredList<Transaction> filtered = new FilteredList<>(data, t -> true);
        TextField search = Ui.field("Search by type or reference");
        search.setMaxWidth(400);
        search.textProperty().addListener((obs, oldText, text) -> filtered.setPredicate(t -> matches(t, text)));

        // striped table
        TableView<Transaction> table = new TableView<>(filtered);
        TableColumn<Transaction, String> date = Ui.column("Date", t -> Ui.date(t.getDate()), false);
        TableColumn<Transaction, String> type = Ui.column("Type", t -> t.getType(), false);
        TableColumn<Transaction, String> amount = Ui.column("Amount", t -> Ui.money(t.getAmount()), true);
        TableColumn<Transaction, String> reference = Ui.column("Reference", t -> t.getReference(), false);
        table.getColumns().add(date);
        table.getColumns().add(type);
        table.getColumns().add(amount);
        table.getColumns().add(reference);
        Ui.columnWidths(table, 0.25, 0.20, 0.22, 0.29);
        table.setPlaceholder(new Label("Select an account to see its transactions."));
        VBox.setVgrow(table, Priority.ALWAYS);

        Label message = Ui.message();
        accounts.valueProperty().addListener((obs, oldValue, selected) -> {
            if (selected == null) return;
            nav.setSelectedAccount(selected.getAccountNumber());
            try {
                data.setAll(transactionController.getHistory(selected.getAccountNumber()));
                message.setText("");
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });
        for (Account a : list) {
            if (a.getAccountNumber().equals(preselect)) accounts.setValue(a);
        }

        root = Ui.sidebar(nav, "history", Ui.title("Transaction History"), Ui.label("Account"), accounts,
                search, table, message);
    }

    private static boolean matches(Transaction t, String text) {
        if (text == null || text.isBlank())
            return true;
        String s = text.trim().toLowerCase();
        String reference = t.getReference() == null ? "" : t.getReference().toLowerCase();
        return t.getType().toLowerCase().contains(s) || reference.contains(s);
    }

    public Parent getRoot() { return root; }
}
