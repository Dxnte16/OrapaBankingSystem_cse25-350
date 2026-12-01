package bank.view;

import bank.controller.CustomerController;
import bank.exception.BankException;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Register New Customer screen. */
public class RegisterView {
    private final Parent root;

    public RegisterView(CustomerController customerController, Navigator nav) {
        TextField firstName = Ui.field("First name");
        TextField surname = Ui.field("Surname");
        TextField address = Ui.field("Home address");
        TextField username = Ui.field("Choose a username");
        PasswordField password = Ui.password("Choose a password");
        PasswordField confirm = Ui.password("Type the password again");
        CheckBox show = Ui.showPassword();   // one tick box shows both password fields

        VBox first = new VBox(4, Ui.label("First name"), firstName);
        VBox last = new VBox(4, Ui.label("Surname"), surname);
        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(last, Priority.ALWAYS);
        HBox names = new HBox(16, first, last);

        Label message = Ui.message();
        Button register = Ui.primary("Register");
        register.setMaxWidth(Double.MAX_VALUE);
        Button back = Ui.secondary("Back to Log In");
        back.setMaxWidth(Double.MAX_VALUE);

        register.setOnAction(e -> {
            try {
                customerController.register(firstName.getText(), surname.getText(), address.getText(),
                        username.getText(), password.getText(), confirm.getText());
                Ui.success(message, "Registered! You can now log in.");
                firstName.clear();
                surname.clear();
                address.clear();
                username.clear();
                password.clear();
                confirm.clear();
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });
        back.setOnAction(e -> nav.showLogin());

        root = Ui.centred(460, Ui.brand(), Ui.title("Create your account"), names,
                Ui.label("Address"), address,
                Ui.label("Username"), username,
                Ui.label("Password"), Ui.stacked(password, show),
                Ui.label("Confirm password"), Ui.stacked(confirm, show), show,
                register, back, message);
    }

    public Parent getRoot() { return root; }
}
