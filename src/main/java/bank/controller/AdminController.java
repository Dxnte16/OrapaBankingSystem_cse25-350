
package bank.controller;

import bank.dao.CustomerDAO;
import bank.exception.BankException;
import bank.model.Customer;
import java.util.List;

public class AdminController {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public void login(String username, String password) {

        String enteredUsername = username == null ? "" : username.trim();
        String enteredPassword = password == null ? "" : password.trim();

        if (enteredUsername.equals("admin") && enteredPassword.equals("000")) {
            System.out.println("Administrator login successful");
        } else {
            throw new BankException("Incorrect administrator username or password");
        }
    }

    public List<Customer> getCustomers() {
        return customerDAO.findAll();
    }
}

