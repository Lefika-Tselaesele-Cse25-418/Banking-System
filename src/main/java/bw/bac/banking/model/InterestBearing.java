package bw.bac.banking.model;

/** Contract for accounts that earn monthly interest. */
public interface InterestBearing {
    /** Monthly rate as a fraction, e.g. 0.05 for 5%. */
    double getMonthlyInterestRate();

    /** Interest due this month, based on the current balance. */
    double calculateInterest();

    /** Credits this month's interest to the account. */
    void payInterest();
}
