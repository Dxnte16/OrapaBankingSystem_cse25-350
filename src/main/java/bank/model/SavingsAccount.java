package bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double RATE = 0.0005; // 0.05% monthly

    public SavingsAccount(String accountNumber, String branch, Customer owner) {
        super(accountNumber, branch, owner);
    }

    @Override
    public boolean withdraw(double amount) {
        return false; // savings accounts do not allow withdrawals
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * RATE;
    }

    @Override
    public String getAccountType() { return "SAVINGS"; }
}