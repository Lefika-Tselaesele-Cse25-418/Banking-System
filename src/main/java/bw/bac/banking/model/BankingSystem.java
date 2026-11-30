package bw.bac.banking.model;

import java.util.*;

/** Core domain facade (the BankingSystem class on the class diagram). No GUI or database code here. */
public class BankingSystem {
    private final String name;
    private final String branch;
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public BankingSystem(String name, String branch) { this.name = name; this.branch = branch; }

    public Customer registerCustomer(String firstName, String surname, String address, String username,
                                     String password, String employerName, String employerAddress) {
        for (Customer c : customers.values())
            if (c.getUsername().equalsIgnoreCase(username == null ? "" : username.trim()))
                throw new BankingException("Username already taken: " + username);
        String id = "C" + (1001 + customers.size());
        Customer c = new Customer(id, firstName, surname, address, username, password, employerName, employerAddress);
        customers.put(id, c);
        return c;
    }

    public Customer login(String username, String password) {
        for (Customer c : customers.values())
            if (c.getUsername().equalsIgnoreCase(username == null ? "" : username.trim()) && c.checkPassword(password))
                return c;
        throw new BankingException("Invalid username or password.");
    }

    public Account openAccount(Customer customer, AccountType type, double openingDeposit) {
        if (customer == null || !customers.containsKey(customer.getCustomerId()))
            throw new BankingException("Customer must be registered before opening an account.");
        String number = type.getPrefix() + (1001 + accounts.size());
        Account account;
        switch (type) {
            case SAVINGS:    account = new SavingsAccount(number, branch, customer, openingDeposit); break;
            case INVESTMENT: account = new InvestmentAccount(number, branch, customer, openingDeposit); break;
            case CHEQUE:     account = new ChequeAccount(number, branch, customer, openingDeposit); break;
            default: throw new BankingException("Unknown account type.");
        }
        accounts.put(number, account);
        customer.addAccount(account);
        return account;
    }

    public void depositFunds(String accountNumber, double amount) {
        findAccount(accountNumber).deposit(amount);
    }

    public void withdrawFunds(String accountNumber, double amount) {
        Account a = findAccount(accountNumber);
        if (!(a instanceof Withdrawable))
            throw new BankingException(a.getAccountType() + "s do not allow withdrawals.");
        ((Withdrawable) a).withdraw(amount);
    }

    /** Polymorphism: each InterestBearing account pays its own rate. Returns the accounts that were paid. */
    public List<Account> processInterests() {
        List<Account> paid = new ArrayList<>();
        for (Account a : accounts.values()) {
            if (a instanceof InterestBearing) {
                InterestBearing ib = (InterestBearing) a;
                if (ib.calculateInterest() > 0) { ib.payInterest(); paid.add(a); }
            }
        }
        return paid;
    }

    public Account findAccount(String accountNumber) {
        Account a = accounts.get(accountNumber);
        if (a == null) throw new BankingException("Account not found: " + accountNumber);
        return a;
    }

    /** Used when loading stored data at start-up (no validation, no new transactions). */
    public void restore(Customer c) { customers.put(c.getCustomerId(), c); }
    public void restore(Account a) { accounts.put(a.getAccountNumber(), a); a.getOwner().addAccount(a); }

    public Collection<Customer> getCustomers() { return Collections.unmodifiableCollection(customers.values()); }
    public Collection<Account> getAccounts() { return Collections.unmodifiableCollection(accounts.values()); }
    public String getName() { return name; }
    public String getBranch() { return branch; }
}
