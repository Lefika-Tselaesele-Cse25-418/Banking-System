package bw.bac.banking.controller;

import bw.bac.banking.model.*;

import java.util.ArrayList;
import java.util.List;

/** Validates input from the account screens, runs the business logic, then saves through the DAOs. */
public class AccountController {
    private final AppContext ctx;

    public AccountController(AppContext ctx) { this.ctx = ctx; }

    public String getCustomerName() { return requireLogin().getFullName(); }

    public List<String> getAccountTypeNames() {
        List<String> names = new ArrayList<>();
        for (AccountType t : AccountType.values()) names.add(t.getLabel());
        return names;
    }

    public List<AccountRow> getAccountRows() {
        List<AccountRow> rows = new ArrayList<>();
        for (Account a : requireLogin().getAccounts())
            rows.add(new AccountRow(a.getAccountNumber(), a.getAccountType(), a.getBranch(),
                    String.format("%.2f", a.getBalance())));
        return rows;
    }

    public String openAccount(String typeLabel, String openingDepositText) {
        Customer c = requireLogin();
        double opening = parseAmount(openingDepositText, true);
        Account a = ctx.getSystem().openAccount(c, AccountType.fromLabel(typeLabel), opening);
        ctx.getAccountDAO().insert(a);
        for (Transaction t : a.getTransactions()) ctx.getTransactionDAO().insert(a.getAccountNumber(), t);
        return a.getAccountType() + " " + a.getAccountNumber() + " opened.";
    }

    public String deposit(String accountNumber, String amountText) {
        Account a = ownedAccount(accountNumber);
        ctx.getSystem().depositFunds(accountNumber, parseAmount(amountText, false));
        save(a);
        return String.format("Deposit successful. New balance: BWP %.2f", a.getBalance());
    }

    public String withdraw(String accountNumber, String amountText) {
        Account a = ownedAccount(accountNumber);
        ctx.getSystem().withdrawFunds(accountNumber, parseAmount(amountText, false));
        save(a);
        return String.format("Withdrawal successful. New balance: BWP %.2f", a.getBalance());
    }

    public String getStatement(String accountNumber) {
        Account a = ownedAccount(accountNumber);
        StringBuilder sb = new StringBuilder(a.toString()).append("\n\n");
        for (Transaction t : a.getTransactions()) sb.append(t).append("\n");
        return sb.toString();
    }

    /** Bank-wide month-end run (the "processInterests" operation on the class diagram). */
    public String processInterests() {
        requireLogin();
        List<Account> paid = ctx.getSystem().processInterests();
        for (Account a : paid) save(a);
        return "Interest paid to " + paid.size() + " account(s).";
    }

    // ---- helpers ----
    private void save(Account a) {
        ctx.getAccountDAO().updateBalance(a);
        ctx.getTransactionDAO().insert(a.getAccountNumber(), a.getLastTransaction());
    }

    private Customer requireLogin() {
        Customer c = ctx.getCurrentCustomer();
        if (c == null) throw new BankingException("You are not logged in.");
        return c;
    }

    private Account ownedAccount(String accountNumber) {
        Account a = requireLogin().getAccount(accountNumber);
        if (a == null) throw new BankingException("Please select one of your accounts first.");
        return a;
    }

    private double parseAmount(String text, boolean allowZero) {
        if (text == null || text.trim().isEmpty()) throw new BankingException("Please enter an amount.");
        double v;
        try { v = Double.parseDouble(text.trim()); }
        catch (NumberFormatException e) { throw new BankingException("Enter a valid number for the amount."); }
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new BankingException("Enter a valid number for the amount.");
        if (v < 0 || (v == 0 && !allowZero))
            throw new BankingException(allowZero ? "Amount cannot be negative." : "Amount must be greater than zero.");
        return v;
    }
}
