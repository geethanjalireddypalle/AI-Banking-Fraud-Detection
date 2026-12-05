package com.intelliguard.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

public class FraudDetectionService {

    private static final Path HISTORY_FILE =
            Paths.get("transaction-history.csv");

    private Set<String> transactionIds = new HashSet<>();

    public FraudDetectionService() {
        loadTransactionIds();
    }

    public boolean checkDuplicateTransaction(String transactionId) {
        if (transactionIds.contains(transactionId)) {
            System.out.println("ALERT: Duplicate Transaction Detected!");
            return true;
        }

        transactionIds.add(transactionId);
        System.out.println("Transaction ID is Valid.");
        return false;
    }

    public boolean checkHighValueTransaction(double amount) {
        if (amount > 50000) {
            System.out.println("ALERT: High-Value Transaction Detected!");
            return true;
        }

        System.out.println("Transaction Amount is Normal.");
        return false;
    }

    private void loadTransactionIds() {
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

                String transactionId = readFirstCsvField(line);

                if (transactionId != null
                        && !transactionId.trim().isEmpty()
                        && !transactionId.equals("MISSING_ID")) {
                    transactionIds.add(transactionId);
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Warning: could not load saved transaction IDs: "
                            + e.getMessage());
        }
    }

    private String readFirstCsvField(String line) {
        if (line == null || line.isEmpty()) {
            return null;
        }

        if (line.charAt(0) != '"') {
            int comma = line.indexOf(',');
            return comma >= 0 ? line.substring(0, comma) : line;
        }

        StringBuilder value = new StringBuilder();

        for (int i = 1; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    return value.toString();
                }
            } else {
                value.append(current);
            }
        }

        return null;
    }
}