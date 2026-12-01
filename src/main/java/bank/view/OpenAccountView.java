package bank.view;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.exception.BankException;
import bank.model.Account;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Open Account screen. */
public class OpenAccountView {
    private final Parent root;

    public OpenAccountView(LoginController loginController, AccountController accountController, Navigator nav) {
        ComboBox<String> type = Ui.combo("Select account type");
        type.getItems().addAll("SAVINGS", "INVESTMENT", "CHEQUE");

        TextField deposit = Ui.field("Opening deposit (Investment: minimum BWP500)");
        TextField company = Ui.field("Employer / company name");
        TextField companyAddress = Ui.field("Employer / company address");

        // only shown when CHEQUE is selected
        VBox chequeBox = new VBox(8, Ui.label("Employer name"), company,
                Ui.label("Employer address"), companyAddress);
        chequeBox.setVisible(false);
        chequeBox.setManaged(false);

        type.valueProperty().addListener((obs, oldValue, newValue) -> {
            boolean cheque = "CHEQUE".equals(newValue);
            chequeBox.setVisible(cheque);
            chequeBox.setManaged(cheque);
        });

        Label message = Ui.message();
        Button open = Ui.primary("Open Account");

        open.setOnAction(e -> {
            try {
                double amount = deposit.getText().isBlank() ? 0 : Double.parseDouble(deposit.getText().trim());
                Account a = accountController.openAccount(loginController.getCurrentCustomer().getCustomerId(),
                        type.getValue(), amount, company.getText(), companyAddress.getText());
                Ui.success(message, "Account opened: " + a.getAccountNumber());
            } catch (NumberFormatException ex) {
                Ui.error(message, "Enter a valid amount");
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });

        root = Ui.sidebar(nav, "open", Ui.title("Open Account"),
                Ui.form(Ui.label("Account type"), type,
                        Ui.label("Opening deposit (BWP)"), deposit,
                        chequeBox, open, message));
    }

    public Parent getRoot() { return root; }
}
