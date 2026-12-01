package bank.model;

public class ChequeAccount extends Account {
    private String companyName;
    private String companyAddress;

    public ChequeAccount(String accountNumber, String branch, Customer owner,
                         String companyName, String companyAddress) {
        super(accountNumber, branch, checkEmployer(owner, companyName, companyAddress));
        this.companyName = companyName;
        this.companyAddress = companyAddress;
    }

    private static Customer checkEmployer(Customer owner, String name, String address) {
        if (name == null || name.isBlank() || address == null || address.isBlank())
            throw new IllegalArgumentException("Cheque account requires the employer's name and address");
        return owner;
    }

    @Override
    public boolean withdraw(double amount) {
        return debit(amount, "Withdrawal");
    }

    public String getCompanyName() { return companyName; }
    public String getCompanyAddress() { return companyAddress; }

    @Override
    public String getAccountType() { return "CHEQUE"; }
}