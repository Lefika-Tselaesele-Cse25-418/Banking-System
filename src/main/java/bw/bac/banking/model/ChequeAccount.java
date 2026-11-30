package bw.bac.banking.model;

import java.util.List;

/** Salary account: deposits and withdrawals of any amount; only for employed customers. */
public class ChequeAccount extends Account implements Withdrawable {

    public ChequeAccount(String accountNumber, String branch, Customer owner, double openingDeposit) {
        super(accountNumber, branch, requireEmployed(owner), openingDeposit);
    }

    public ChequeAccount(String accountNumber, String branch, Customer owner, double balance,
                         List<Transaction> history) {
        super(accountNumber, branch, owner, balance, history);
    }

    private static Customer requireEmployed(Customer owner) {
        if (owner != null && !owner.isEmployed())
            throw new BankingException("A Cheque account can only be opened for a working customer "
                    + "(employer name and address required).");
        return owner;
    }

    @Override public AccountType getType() { return AccountType.CHEQUE; }

    @Override
    public void withdraw(double amount) { debit(amount, "Withdrawal"); }
}
