package bank.view;

import bank.controller.AdminController;
import bank.exception.BankException;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Administrator sign-in screen. */
public class AdminLoginView {
    private final Parent root;

    public AdminLoginView(AdminController controller, Navigator nav) {
        TextField username = Ui.field("Admin username");
        PasswordField password = Ui.password("Admin password");
        CheckBox show = Ui.showPassword();
        Label message = Ui.message();
        Button login = Ui.primary("Admin Log In");
        Button back = Ui.secondary("Back to Customer Login");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);   // pressing Enter also logs in
        back.setMaxWidth(Double.MAX_VALUE);

        login.setOnAction(e -> {
            try {
                controller.login(username.getText(), password.getText());
                nav.showAdminDashboard();
            } catch (BankException ex) {
                Ui.error(message, ex.getMessage());
            }
        });
        back.setOnAction(e -> nav.showLogin());

        root = Ui.centred(380, Ui.brand(), Ui.title("Administrator Login"),
                Ui.label("Username"), username,
                Ui.label("Password"), Ui.stacked(password, show), show,
                login, message, back);
    }

    public Parent getRoot() { return root; }
}
