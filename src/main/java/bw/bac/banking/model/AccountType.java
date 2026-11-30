package bw.bac.banking.model;

public enum AccountType {
    SAVINGS("Savings", "SAV"), INVESTMENT("Investment", "INV"), CHEQUE("Cheque", "CHQ");

    private final String label;
    private final String prefix;

    AccountType(String label, String prefix) { this.label = label; this.prefix = prefix; }

    public String getLabel() { return label; }
    public String getPrefix() { return prefix; }

    public static AccountType fromLabel(String label) {
        for (AccountType t : values())
            if (t.label.equalsIgnoreCase(label)) return t;
        throw new BankingException("Unknown account type: " + label);
    }
}
