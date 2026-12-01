package bank.controller;

import bank.dao.CustomerDAO;
import bank.exception.BankException;
import bank.model.Customer;

/** Handles logging in and out, and remembers who is logged in. */
public class LoginController {
    private CustomerDAO customerDAO = new CustomerDAO();
    private Customer currentCustomer;

    public Customer login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new BankException("Enter your username and password");

        Customer customer = customerDAO.findByUsername(username.trim());
        if (customer == null || !customer.authenticate(password))
            throw new BankException("Wrong username or password");

        currentCustomer = customer;
        return customer;
    }

    public void logout() {
        currentCustomer = null;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public boolean isLoggedIn() {
        return currentCustomer != null;
    }
}
