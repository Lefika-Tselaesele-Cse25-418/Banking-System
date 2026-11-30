package bw.bac.banking.model;

import java.util.List;

/** Earns 0.05% monthly interest. Deposits only - NO withdrawals. */
public class SavingsAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String branch, Customer owner, double openingDeposit) {
        super(accountNumber, branch, owner, openingDeposit);
    }

    public SavingsAccount(String accountNumber, String branch, Customer owner, double balance,
                          List<Transaction> history) {
        super(accountNumber, branch, owner, balance, history);
    }

    @Override public AccountType getType() { return AccountType.SAVINGS; }
    @Override public double getMonthlyInterestRate() { return MONTHLY_RATE; }

    @Override
    public double calculateInterest() { return Math.round(getBalance() * MONTHLY_RATE * 100) / 100.0; }

    @Override
    public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) credit(interest, TransactionType.INTEREST, "Monthly interest @ 0.05%");
    }
}
