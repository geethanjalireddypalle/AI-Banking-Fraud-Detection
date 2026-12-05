package com.intelliguard.service;

import com.intelliguard.model.Account;
import com.intelliguard.model.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    private static final double MINIMUM_REMAINING_BALANCE = 1000.0;
    private static final Path HISTORY_FILE =
            Paths.get("transaction-history.csv");
    private static final String HISTORY_HEADER =
            "transactionId,senderAccount,receiverAccount,amount,status,timestamp";
    private static final String OLD_HISTORY_HEADER =
            "transactionId,senderAccount,receiverAccount,amount,status";

    private FraudDetectionService fraudService = new FraudDetectionService();
    private List<Transaction> transactionHistory = new ArrayList<>();

    private int successfulCount = 0;
    private int blockedCount = 0;
    private double totalSuccessfulAmount = 0;

    public TransactionService() {
        upgradeOldHistoryHeader();
        loadSavedTransactionHistory();
    }

    public boolean transfer(Account sender, Account receiver,
                            String transactionId, double amount) {

        System.out.println("\nChecking transaction: " + transactionId);

        if (sender == null || receiver == null) {
            System.out.println(
                    "Transaction blocked: sender or receiver account is missing.");
            return false;
        }

        if (sender.getAccountNumber() == null
                || sender.getAccountNumber().trim().isEmpty()
                || receiver.getAccountNumber() == null
                || receiver.getAccountNumber().trim().isEmpty()) {
            System.out.println(
                    "Transaction blocked: account numbers cannot be blank.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - INVALID ACCOUNT NUMBER");
            return false;
        }

        if (transactionId == null || transactionId.trim().isEmpty()) {
            System.out.println(
                    "Transaction blocked: transaction ID cannot be blank.");
            recordTransaction(sender, receiver, "MISSING_ID", amount,
                    "BLOCKED - INVALID TRANSACTION ID");
            return false;
        }

        if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
            System.out.println(
                    "Transaction blocked: sender and receiver must be different accounts.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - SAME ACCOUNT");
            return false;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println(
                    "Transaction blocked: amount must be a positive finite number.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - INVALID AMOUNT");
            return false;
        }

        boolean duplicate =
                fraudService.checkDuplicateTransaction(transactionId);
        boolean highValue =
                fraudService.checkHighValueTransaction(amount);

        if (duplicate || highValue) {
            System.out.println("Transaction blocked for review.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - FRAUD CHECK");
            return false;
        }

        if (sender.getBalance() < amount) {
            System.out.println("Insufficient balance!");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - INSUFFICIENT BALANCE");
            return false;
        }

        if (sender.getBalance() - amount < MINIMUM_REMAINING_BALANCE) {
            System.out.println(
                    "Transaction blocked: sender must keep at least Rs. "
                            + MINIMUM_REMAINING_BALANCE + " in the account.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - MINIMUM BALANCE");
            return false;
        }

        if (!Double.isFinite(receiver.getBalance() + amount)) {
            System.out.println(
                    "Transaction blocked: receiver balance would be too large.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - RECEIVER BALANCE LIMIT");
            return false;
        }

        if (!sender.withdraw(amount)) {
            System.out.println("Transaction blocked: withdrawal failed.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - WITHDRAWAL FAILED");
            return false;
        }

        if (!receiver.deposit(amount)) {
            sender.deposit(amount);
            System.out.println("Transaction blocked: deposit failed.");
            recordTransaction(sender, receiver, transactionId, amount,
                    "BLOCKED - DEPOSIT FAILED");
            return false;
        }

        System.out.println("Transaction Successful!");
        System.out.println("Transferred Amount: Rs. " + amount);

        recordTransaction(sender, receiver, transactionId, amount, "SUCCESS");
        return true;
    }

    private void recordTransaction(Account sender, Account receiver,
                                   String transactionId, double amount,
                                   String status) {

        String senderAccountNumber =
                sender.getAccountNumber() == null
                        ? "UNKNOWN"
                        : sender.getAccountNumber();

        String receiverAccountNumber =
                receiver.getAccountNumber() == null
                        ? "UNKNOWN"
                        : receiver.getAccountNumber();

        Transaction transaction = new Transaction(
                transactionId,
                senderAccountNumber,
                receiverAccountNumber,
                amount,
                status
        );

        transactionHistory.add(transaction);

        if ("SUCCESS".equals(status)) {
            successfulCount++;
            totalSuccessfulAmount += amount;
        } else {
            blockedCount++;
        }

        appendTransactionToCsv(transaction);
    }

    private void upgradeOldHistoryHeader() {
        if (!Files.exists(HISTORY_FILE)) {
            return;
        }

        try {
            List<String> lines =
                    Files.readAllLines(HISTORY_FILE, StandardCharsets.UTF_8);

            if (lines.isEmpty() || !OLD_HISTORY_HEADER.equals(lines.get(0))) {
                return;
            }

            List<String> updatedLines = new ArrayList<>();
            updatedLines.add(HISTORY_HEADER);

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);

                if (line.trim().isEmpty()) {
                    updatedLines.add(line);
                } else {
                    updatedLines.add(line + ",\"\"");
                }
            }

            Path temporaryFile =
                    Paths.get(HISTORY_FILE.toString() + ".tmp");

            Files.write(
                    temporaryFile,
                    updatedLines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

            try {
                Files.move(
                        temporaryFile,
                        HISTORY_FILE,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporaryFile,
                        HISTORY_FILE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            System.out.println(
                    "Warning: could not update transaction history format: "
                            + e.getMessage());
        }
    }

    private void loadSavedTransactionHistory() {
        if (!Files.exists(HISTORY_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                HISTORY_FILE, StandardCharsets.UTF_8)) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);

                if (fields.size() != 5 && fields.size() != 6) {
                    continue;
                }

                try {
                    String timestamp = fields.size() == 6
                            && !fields.get(5).trim().isEmpty()
                            ? fields.get(5)
                            : "Not recorded";

                    Transaction transaction = new Transaction(
                            fields.get(0),
                            fields.get(1),
                            fields.get(2),
                            Double.parseDouble(fields.get(3)),
                            fields.get(4),
                            timestamp
                    );

                    transactionHistory.add(transaction);

                } catch (NumberFormatException e) {
                    System.out.println(
                            "Warning: skipped a history row with an invalid amount.");
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Warning: could not load saved transaction history: "
                            + e.getMessage());
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        fields.add(field.toString());
        return fields;
    }

    private void appendTransactionToCsv(Transaction transaction) {
        boolean needsHeader = !Files.exists(HISTORY_FILE);

        try (BufferedWriter writer = Files.newBufferedWriter(
                HISTORY_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (needsHeader) {
                writer.write(HISTORY_HEADER);
                writer.newLine();
            }

            writer.write(csv(transaction.getTransactionId()));
            writer.write(",");
            writer.write(csv(transaction.getSenderAccount()));
            writer.write(",");
            writer.write(csv(transaction.getReceiverAccount()));
            writer.write(",");
            writer.write(Double.toString(transaction.getAmount()));
            writer.write(",");
            writer.write(csv(transaction.getStatus()));
            writer.write(",");
            writer.write(csv(transaction.getTimestamp()));
            writer.newLine();

        } catch (IOException e) {
            System.out.println(
                    "Warning: could not save transaction history: "
                            + e.getMessage());
        }
    }

    private String csv(String value) {
        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public void displayTransactionHistory() {
        System.out.println("\n===== SAVED TRANSACTION HISTORY =====");

        if (transactionHistory.isEmpty()) {
            System.out.println("No saved transactions.");
            return;
        }

        for (Transaction transaction : transactionHistory) {
            transaction.displayTransactionDetails();
            System.out.println("------------------------------");
        }
    }

    public void displayTransactionSummary() {
        System.out.println("\n===== THIS SESSION'S SUMMARY =====");
        System.out.println("Successful transactions: " + successfulCount);
        System.out.println("Blocked transactions: " + blockedCount);
        System.out.println("Total successfully transferred: Rs. "
                + totalSuccessfulAmount);
    }
}