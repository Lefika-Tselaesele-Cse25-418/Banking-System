package bw.bac.banking.controller;

import bw.bac.banking.model.BankingException;
import bw.bac.banking.model.Customer;

/** Handles login, registration and logout requests from the views. */
public class LoginController {
    private final AppContext ctx;

    public LoginController(AppContext ctx) { this.ctx = ctx; }

    /** Returns the customer's display name on success. */
    public String login(String username, String password) {
        if (isBlank(username) || isBlank(password))
            throw new BankingException("Please enter your username and password.");
        Customer c = ctx.getSystem().login(username, password);
        ctx.setCurrentCustomer(c);
        return c.getFullName();
    }

    public void register(String firstName, String surname, String address, String username,
                         String password, String employerName, String employerAddress) {
        if (isBlank(firstName) || isBlank(surname) || isBlank(username))
            throw new BankingException("First name, surname and username are required.");
        if (isBlank(employerName) != isBlank(employerAddress))
            throw new BankingException("Provide both employer name and employer address, or leave both empty.");
        Customer c = ctx.getSystem().registerCustomer(firstName, surname, address, username, password,
                employerName, employerAddress);
        ctx.getCustomerDAO().insert(c);
    }

    public void logout() { ctx.setCurrentCustomer(null); }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
