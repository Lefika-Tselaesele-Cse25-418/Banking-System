package bw.bac.banking.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A bank customer who may hold several accounts. Passwords are stored hashed (SHA-256). */
public class Customer {
    private final String customerId;
    private String firstName;
    private String surname;
    private String address;
    private final String username;
    private final String passwordHash;
    private String employerName;      // needed before a Cheque account can be opened
    private String employerAddress;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String customerId, String firstName, String surname, String address,
                    String username, String password) {
        this(customerId, firstName, surname, address, username, password, false);
    }

    /** Overloaded constructor for an employed customer. */
    public Customer(String customerId, String firstName, String surname, String address,
                    String username, String password, String employerName, String employerAddress) {
        this(customerId, firstName, surname, address, username, password, false);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    private Customer(String customerId, String firstName, String surname, String address,
                     String username, String secret, boolean alreadyHashed) {
        if (isBlank(customerId) || isBlank(firstName) || isBlank(surname) || isBlank(username))
            throw new BankingException("First name, surname and username are required.");
        if (!alreadyHashed && (secret == null || secret.length() < 4))
            throw new BankingException("Password must be at least 4 characters.");
        this.customerId = customerId;
        this.firstName = firstName.trim();
        this.surname = surname.trim();
        this.address = address == null ? "" : address.trim();
        this.username = username.trim();
        this.passwordHash = alreadyHashed ? secret : hash(secret);
    }

    /** Rebuilds a customer loaded from the database (password already hashed). */
    public static Customer restore(String id, String first, String sur, String address, String username,
                                   String passwordHash, String employerName, String employerAddress) {
        Customer c = new Customer(id, first, sur, address, username, passwordHash, true);
        c.employerName = employerName;
        c.employerAddress = employerAddress;
        return c;
    }

    public boolean checkPassword(String password) {
        return password != null && passwordHash.equals(hash(password));
    }

    public boolean isEmployed() { return !isBlank(employerName) && !isBlank(employerAddress); }

    public void addAccount(Account account) {
        if (!accounts.contains(account)) accounts.add(account);
    }

    public Account getAccount(String accountNumber) {
        for (Account a : accounts)
            if (a.getAccountNumber().equals(accountNumber)) return a;
        return null;
    }

    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }

    public double getTotalBalance() {
        double total = 0;
        for (Account a : accounts) total += a.getBalance();
        return total;
    }

    public String getFullName() { return firstName + " " + surname; }
    public String getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmployerName() { return employerName; }
    public String getEmployerAddress() { return employerAddress; }

    public void setAddress(String address) { this.address = address; }
    public void setEmployer(String name, String address) { this.employerName = name; this.employerAddress = address; }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private static String hash(String s) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() { return customerId + " - " + getFullName(); }
}
