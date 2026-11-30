package bw.bac.banking.model;

public class InsufficientFundsException extends BankingException {
    public InsufficientFundsException(String message) { super(message); }
}
