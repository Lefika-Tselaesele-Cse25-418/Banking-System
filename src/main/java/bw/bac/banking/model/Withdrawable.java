package bw.bac.banking.model;

/** Contract for accounts that allow withdrawals (Savings accounts do NOT). */
public interface Withdrawable {
    void withdraw(double amount);
}
