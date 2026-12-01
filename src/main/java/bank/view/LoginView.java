
package bank.view;

import bank.controller.LoginController;
import bank.exception.BankException;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Log In screen. */
public class LoginView {
    private final Parent root;

    public LoginView(LoginController loginController, Navigator nav) {

        TextField username = Ui.field("Username");
        PasswordField password = Ui.password("Password");
        CheckBox show = Ui.showPassword();

        Label message = Ui.message();

        Button login = Ui.primary("Log In");
        Button register = Ui.secondary("Create an account");
        Button admin = Ui.secondary("Administrator Login");

        login.setMaxWidth(Double.MAX_VALUE);
        register.setMaxWidth(Double.MAX_VALUE);
        admin.setMaxWidth(Double.MAX_VALUE);

        login.setDefaultButton(true);

        // Customer login
        login.setOnAction(e -> {
            try {
                loginController.login(username.getText(), password.getText());
                nav.showDashboard();
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });

        // Open registration screen
        register.setOnAction(e -> nav.showRegister());

        // Open administrator login screen
        admin.setOnAction(e -> {
            System.out.println("Administrator Login button clicked");
            nav.showAdminLogin();
        });

        root = Ui.centred(
                380,
                Ui.brand(),
                Ui.title("Welcome back"),
                Ui.label("Username"),
                username,
                Ui.label("Password"),
                Ui.stacked(password, show),
                show,
                login,
                message,
                Ui.hint("New to ORAPA BANK?"),
                register,
                admin
        );
    }

    public Parent getRoot() {
        return root;
    }
}
