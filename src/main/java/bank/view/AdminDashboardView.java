package bank.view;

import bank.controller.AdminController;
import bank.exception.BankException;
import bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Displays registered customers to the administrator. */
public class AdminDashboardView {
    private final Parent root;
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();   // all customers
    private final Label count = Ui.hint("Registered customers");
    private final Label message = Ui.message();

    public AdminDashboardView(AdminController controller, Navigator nav) {
        Label title = Ui.title("Customer Management");

        // search box: filters the table while the administrator types
        TextField search = Ui.field("Search customers by name or username");
        search.setMaxWidth(420);
        FilteredList<Customer> filtered = new FilteredList<>(customers, c -> true);
        search.textProperty().addListener((obs, oldText, text) -> filtered.setPredicate(c -> matches(c, text)));

        TableView<Customer> table = new TableView<>(filtered);
        TableColumn<Customer, String> id = Ui.column("Customer ID", c -> String.valueOf(c.getCustomerId()), false);
        TableColumn<Customer, String> first = Ui.column("First Name", c -> c.getFirstName(), false);
        TableColumn<Customer, String> surname = Ui.column("Surname", c -> c.getSurname(), false);
        TableColumn<Customer, String> address = Ui.column("Address", c -> c.getAddress(), false);
        TableColumn<Customer, String> username = Ui.column("Username", c -> c.getUsername(), false);
        table.getColumns().add(id);
        table.getColumns().add(first);
        table.getColumns().add(surname);
        table.getColumns().add(address);
        table.getColumns().add(username);
        Ui.columnWidths(table, 0.12, 0.18, 0.18, 0.30, 0.22);
        table.setPlaceholder(new Label("No customers to show."));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refresh = Ui.secondary("Refresh Customers");
        refresh.setOnAction(e -> load(controller));
        Button logout = Ui.primary("Log Out");
        logout.setOnAction(e -> nav.showLogin());
        HBox actions = new HBox(10, refresh, logout);

        VBox content = new VBox(14, title, count, search, table, actions, message);
        content.setPadding(new Insets(25));
        BorderPane page = new BorderPane(content);
        page.getStyleClass().add("page");

        load(controller);
        root = page;
    }

    /** Reads the customers again (used at the start and by the Refresh button). */
    private void load(AdminController controller) {
        try {
            customers.setAll(controller.getCustomers());
            count.setText("Total registered customers: " + customers.size());
            message.setText("");
        } catch (BankException ex) {
            Ui.error(message, ex.getMessage());
        }
    }

    private static boolean matches(Customer c, String text) {
        if (text == null || text.isBlank())
            return true;
        String t = text.trim().toLowerCase();
        return c.getFirstName().toLowerCase().contains(t)
                || c.getSurname().toLowerCase().contains(t)
                || c.getUsername().toLowerCase().contains(t);
    }

    public Parent getRoot() { return root; }
}
