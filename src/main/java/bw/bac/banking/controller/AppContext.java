package bw.bac.banking.controller;

import bw.bac.banking.dao.*;
import bw.bac.banking.model.*;

import java.util.HashMap;
import java.util.Map;

/** Shared state for the controllers: the domain model, the DAOs and the logged-in customer. */
public class AppContext {
    private final BankingSystem system = new BankingSystem("BAC Bank", "Gaborone Main");
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private Customer currentCustomer;

    /** Creates the schema if needed and loads all stored data into the domain model. */
    public AppContext() {
        Database.initSchema();
        Map<String, Customer> byId = new HashMap<>();
        for (Customer c : customerDAO.findAll()) { system.restore(c); byId.put(c.getCustomerId(), c); }
        for (Account a : accountDAO.findAll(byId)) system.restore(a);
    }

    public BankingSystem getSystem() { return system; }
    public CustomerDAO getCustomerDAO() { return customerDAO; }
    public AccountDAO getAccountDAO() { return accountDAO; }
    public TransactionDAO getTransactionDAO() { return transactionDAO; }
    public Customer getCurrentCustomer() { return currentCustomer; }
    public void setCurrentCustomer(Customer c) { this.currentCustomer = c; }
}
