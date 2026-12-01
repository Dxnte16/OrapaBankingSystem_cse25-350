package bank.controller;

import bank.dao.CustomerDAO;
import bank.exception.BankException;
import bank.model.Customer;

/** Handles registering new customers. */
public class CustomerController {
    private CustomerDAO customerDAO = new CustomerDAO();

    public Customer register(String firstName, String surname, String address,
                             String username, String password, String confirmPassword) {
        if (password == null || password.length() < 3)
            throw new BankException("Password must be at least 3 characters");
        if (!password.equals(confirmPassword))
            throw new BankException("The two passwords do not match");

        Customer customer = new Customer(0, clean(firstName), clean(surname), clean(address),
                clean(username), Customer.hash(password));
        try {
            customer.register();   // the model checks that nothing is empty
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage());
        }

        if (customerDAO.findByUsername(customer.getUsername()) != null)
            throw new BankException("That username is already taken");

        return customerDAO.save(customer);
    }

    private String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
