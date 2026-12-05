package com.intelliguard.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String transactionId;
    private String senderAccount;
    private String receiverAccount;
    private double amount;
    private String status;
    private String timestamp;

    public Transaction(String transactionId, String senderAccount,
                       String receiverAccount, double amount, String status) {
        this(transactionId, senderAccount, receiverAccount,
                amount, status, currentTimestamp());
    }

    public Transaction(String transactionId, String senderAccount,
                       String receiverAccount, double amount,
                       String status, String timestamp) {
        this.transactionId = transactionId;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.status = status;
        this.timestamp = timestamp;
    }

    private static String currentTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FORMAT);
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

    public String getTimestamp() {
        return timestamp;
    }

    public void displayTransactionDetails() {
        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Sender Account: " + senderAccount);
        System.out.println("Receiver Account: " + receiverAccount);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Status: " + status);
        System.out.println("Timestamp: " + timestamp);
    }
}