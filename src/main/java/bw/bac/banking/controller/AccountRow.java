package bw.bac.banking.controller;

/** Display-only snapshot of an account, so views never touch domain classes. */
public class AccountRow {
    private final String accountNumber;
    private final String type;
    private final String branch;
    private final String balance;

    public AccountRow(String accountNumber, String type, String branch, String balance) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.branch = branch;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public String getBranch() { return branch; }
    public String getBalance() { return balance; }
}
