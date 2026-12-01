package bank.model;

public class InvestmentAccount extends Account implements InterestBearing {
    public static final double MINIMUM_DEPOSIT = 500.00;
    private static final double RATE = 0.05; // 5% monthly
    private double minimumDeposit = MINIMUM_DEPOSIT;

    /** Opens a NEW investment account (needs an opening deposit of at least BWP500). */
    public InvestmentAccount(String accountNumber, String branch, Customer owner, double initialDeposit) {
        super(accountNumber, branch, checkOpening(owner, initialDeposit));
        deposit(initialDeposit, "Opening deposit");
    }

    /** Re-creates an EXISTING investment account loaded from the database. */
    public InvestmentAccount(String accountNumber, String branch, Customer owner,
                             double currentBalance, boolean existing) {
        super(accountNumber, branch, owner);
        loadBalance(currentBalance);
    }

    private static Customer checkOpening(Customer owner, double initialDeposit) {
        if (initialDeposit < MINIMUM_DEPOSIT)
            throw new IllegalArgumentException("Investment account needs an opening deposit of at least BWP500.00");
        return owner;
    }

    @Override
    public boolean withdraw(double amount) {
        return debit(amount, "Withdrawal");
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * RATE;
    }

    public double getMinimumDeposit() { return minimumDeposit; }

    @Override
    public String getAccountType() { return "INVESTMENT"; }
}