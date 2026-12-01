package bank.model;

import java.util.Date;

public class Transaction {
    private int transactionId;
    private String type;
    private double amount;
    private Date date;
    private String reference;

    public Transaction(String type, double amount, String reference) {
        this.type = type;
        this.amount = amount;
        this.reference = reference;
        this.date = new Date();
    }

    public Transaction(int transactionId, String type, double amount, Date date, String reference) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.reference = reference;
    }

    public int getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public Date getDate() { return date; }
    public String getReference() { return reference; }

    public String getDetails() {
        return type + " | BWP " + String.format("%.2f", amount) + " | " + date + " | " + reference;
    }
}