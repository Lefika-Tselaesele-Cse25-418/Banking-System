package bw.bac.banking.model;

import java.time.LocalDateTime;

/** Immutable record of a single movement of money on an account. */
public final class Transaction {
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(TransactionType type, double amount, double balanceAfter, String description) {
        this(type, amount, balanceAfter, description, LocalDateTime.now());
    }

    /** Used by the DAO layer to rebuild a stored transaction. */
    public Transaction(TransactionType type, double amount, double balanceAfter,
                       String description, LocalDateTime timestamp) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = timestamp;
    }

    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s | %-15s | BWP %10.2f | balance BWP %10.2f | %s",
                timestamp.withNano(0), type, amount, balanceAfter, description);
    }
}
