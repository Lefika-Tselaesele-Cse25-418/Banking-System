package bw.bac.banking.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Abstract base for all accounts. An account cannot exist without an owning Customer. */
public abstract class Account {
    private final String accountNumber;
    private final String branch;
    private final Customer owner;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();

    /** Opens a brand-new account. */
    protected Account(String accountNumber, String branch, Customer owner, double openingDeposit) {
        if (owner == null) throw new BankingException("An account cannot exist without a customer.");
        if (openingDeposit < 0) throw new BankingException("Opening deposit cannot be negative.");
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.owner = owner;
        if (openingDeposit > 0) credit(openingDeposit, TransactionType.OPENING_DEPOSIT, "Opening deposit");
    }

    /** Rebuilds an existing account loaded from the database. */
    protected Account(String accountNumber, String branch, Customer owner, double balance,
                      List<Transaction> history) {
        if (owner == null) throw new BankingException("An account cannot exist without a customer.");
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.owner = owner;
        this.balance = balance;
        this.transactions.addAll(history);
    }

    public abstract AccountType getType();

    public String getAccountType() { return getType().getLabel() + " Account"; }

    /** Overloaded: deposit with a default description. */
    public void deposit(double amount) { deposit(amount, "Deposit"); }

    /** Overloaded: deposit with a custom description. */
    public void deposit(double amount, String description) {
        if (amount <= 0) throw new BankingException("Deposit amount must be greater than zero.");
        credit(amount, TransactionType.DEPOSIT, description);
    }

    protected void credit(double amount, TransactionType type, String description) {
        balance += amount;
        transactions.add(new Transaction(type, amount, balance, description));
    }

    protected void debit(double amount, String description) {
        if (amount <= 0) throw new BankingException("Withdrawal amount must be greater than zero.");
        if (amount > balance)
            throw new InsufficientFundsException(String.format("Insufficient funds: balance is BWP %.2f", balance));
        balance -= amount;
        transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance, description));
    }

    public String getAccountNumber() { return accountNumber; }
    public String getBranch() { return branch; }
    public Customer getOwner() { return owner; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }
    public Transaction getLastTransaction() { return transactions.get(transactions.size() - 1); }

    @Override
    public String toString() {
        return String.format("%s [%s] %s | branch: %s | balance: BWP %.2f",
                getAccountType(), accountNumber, owner, branch, balance);
    }
}
