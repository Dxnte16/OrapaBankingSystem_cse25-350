package bank.view;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.controller.TransactionController;
import bank.exception.BankException;
import bank.model.Account;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

/** Deposit Funds / Withdraw Funds screen (the same screen is used for both). */
public class TransactionView {
    private final Parent root;

    public TransactionView(String type, String preselect, LoginController loginController,
                           AccountController accountController, TransactionController transactionController,
                           Navigator nav) {
        boolean isDeposit = type.equals("DEPOSIT");

        List<Account> list = accountController.getAccounts(loginController.getCurrentCustomer().getCustomerId());
        ComboBox<Account> accounts = Ui.combo("Select an account");
        accounts.setItems(FXCollections.observableArrayList(list));
        for (Account a : list) {
            if (a.getAccountNumber().equals(preselect))
                accounts.setValue(a);
        }

        accounts.valueProperty().addListener((obs, oldValue, a) -> {
            if (a != null)
                nav.setSelectedAccount(a.getAccountNumber());
        });

        TextField amount = Ui.field("Amount in BWP");
        TextField reference = Ui.field("Reference (optional)");

        // the reference is only used for deposits
        VBox referenceBox = new VBox(8, Ui.label("Reference"), reference);
        referenceBox.setVisible(isDeposit);
        referenceBox.setManaged(isDeposit);

        Label message = Ui.message();
        Button submit = Ui.primary(isDeposit ? "Deposit" : "Withdraw");

        submit.setOnAction(e -> {
            try {
                Account chosen = accounts.getValue();
                if (chosen == null) {
                    Ui.error(message, "Select an account first");
                    return;
                }
                double value = Double.parseDouble(amount.getText().trim());
                double newBalance;
                if (isDeposit)
                    newBalance = transactionController.deposit(chosen.getAccountNumber(), value, reference.getText());
                else
                    newBalance = transactionController.withdraw(chosen.getAccountNumber(), value);
                Ui.success(message, (isDeposit ? "Deposit" : "Withdrawal") + " successful. New balance: "
                        + Ui.money(newBalance));
                amount.clear();
                reference.clear();
            } catch (NumberFormatException ex) {
                Ui.error(message, "Enter a valid amount");
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });

        root = Ui.sidebar(nav, isDeposit ? "deposit" : "withdraw",
                Ui.title(isDeposit ? "Deposit Funds" : "Withdraw Funds"),
                Ui.form(Ui.label("Account"), accounts,
                        Ui.label("Amount (BWP)"), amount,
                        referenceBox, submit, message));
    }

    public Parent getRoot() { return root; }
}
