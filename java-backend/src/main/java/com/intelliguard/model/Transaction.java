package com.intelliguard.model;

public class Transaction {

    private String transactionId;
    private String senderAccount;
    private String receiverAccount;
    private double amount;
    private String status;

    public Transaction(String transactionId, String senderAccount,
                       String receiverAccount, double amount, String status) {
        this.transactionId = transactionId;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getSenderAccount() {
        return senderAccount;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public void displayTransactionDetails() {
        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Sender Account: " + senderAccount);
        System.out.println("Receiver Account: " + receiverAccount);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Status: " + status);
    }
}