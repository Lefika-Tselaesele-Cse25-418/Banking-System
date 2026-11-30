package bw.bac.banking.model;

import java.util.List;

/** Earns 5% monthly interest. Deposits and withdrawals allowed; BWP500 minimum to open. */
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    public static final double MONTHLY_RATE = 0.05;
    public static final double MINIMUM_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, String branch, Customer owner, double openingDeposit) {
        super(accountNumber, branch, owner, validateOpening(openingDeposit));
    }

    public InvestmentAccount(String accountNumber, String branch, Customer owner, double balance,
                             List<Transaction> history) {
        super(accountNumber, branch, owner, balance, history);
    }

    private static double validateOpening(double amount) {
        if (amount < MINIMUM_OPENING_DEPOSIT)
            throw new BankingException("An Investment account requires an initial deposit of at least BWP500.00.");
        return amount;
    }

    @Override public AccountType getType() { return AccountType.INVESTMENT; }
    @Override public double getMonthlyInterestRate() { return MONTHLY_RATE; }

    @Override
    public double calculateInterest() { return Math.round(getBalance() * MONTHLY_RATE * 100) / 100.0; }

    @Override
    public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) credit(interest, TransactionType.INTEREST, "Monthly interest @ 5%");
    }

    @Override
    public void withdraw(double amount) { debit(amount, "Withdrawal"); }
}
