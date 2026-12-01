package bank.view;

import bank.controller.AdminController;
import bank.exception.BankException;
import bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.collections.transformation.FilteredList;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

/** Displays registered customers to the administrator. */
public class AdminDashboardView {
    private final Parent root;
    public AdminDashboardView(AdminController controller, Navigator nav) {
        Label title = Ui.title("Customer Management");
        Label count = Ui.hint("Registered customers");
        Label message = Ui.message();
        TableView<Customer> table = new TableView<>();
        TableColumn<Customer, String> id = Ui.column("Customer ID", c -> String.valueOf(c.getCustomerId()), false);
        TableColumn<Customer, String> first = Ui.column("First Name", Customer::getFirstName, false);
        TableColumn<Customer, String> surname = Ui.column("Surname", Customer::getSurname, false);
        TableColumn<Customer, String> address = Ui.column("Address", Customer::getAddress, false);
        TableColumn<Customer, String> username = Ui.column("Username", Customer::getUsername, false);
        table.getColumns().addAll(id, first, surname, address, username);
        Ui.columnWidths(table, .12, .18, .18, .30, .18);
        TextField search = Ui.field("Search customers by name or username");
        search.setMaxWidth(420);
        FilteredList<Customer> filtered = new FilteredList<>(FXCollections.observableArrayList(), c -> true);
        table.setItems(filtered);
        search.textProperty().addListener((o, old, value) -> filtered.setPredicate(c -> {
            if (value == null || value.isBlank()) return true;
            String q = value.toLowerCase();
            return c.getFirstName().toLowerCase().contains(q) || c.getSurname().toLowerCase().contains(q)
                    || c.getUsername().toLowerCase().contains(q);
        }));
        Button refresh = Ui.secondary("Refresh Customers");
        refresh.setOnAction(e -> load(controller, filtered, count, message));
        Button logout = Ui.primary("Log Out");
        logout.setOnAction(e -> nav.showLogin());
        HBox actions = new HBox(10, refresh, logout);
        VBox content = new VBox(14, title, count, search, table, actions, message);
        content.setPadding(new Insets(25));
        VBox.setVgrow(table, Priority.ALWAYS);
        BorderPane page = new BorderPane(content);
        page.getStyleClass().add("page");
        load(controller, filtered, count, message);
        root = page;
    }

    private void load(AdminController controller, FilteredList<Customer> customers, Label count, Label message) {
        try {
            customers.getSource().setAll(controller.getCustomers());
            count.setText("Total registered customers: " + customers.getSource().size());
            message.setText("");
        } catch (BankException ex) {
            Ui.error(message, ex.getMessage());
        }
    }
    public Parent getRoot() { return root; }
}
