package bw.bac.banking.model;

/** Base exception for all business-rule violations in the banking domain. */
public class BankingException extends RuntimeException {
    public BankingException(String message) { super(message); }
}
