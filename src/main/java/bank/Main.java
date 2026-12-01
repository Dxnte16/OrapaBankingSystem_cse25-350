package bank;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.controller.TransactionController;
import bank.dao.DBConnection;
import bank.exception.BankException;
import bank.util.SampleData;
import bank.view.Navigator;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/** Starts ORAPA BANK. */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            DBConnection.createTables();
            SampleData.loadIfEmpty();
        } catch (BankException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return;
        }

        Navigator nav = new Navigator(stage, new LoginController(), new CustomerController(),
                new AccountController(), new TransactionController());
        nav.showLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
