package com.example.demo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TransactionController {

    private static final Path HISTORY_FILE =
            Paths.get("..", "..", "transaction-history.csv");

    @GetMapping("/api/transactions")
    public List<Map<String, Object>> getTransactions() throws IOException {
        return readTransactions();
    }

    @GetMapping("/api/transactions/{transactionId}")
    public List<Map<String, Object>> getTransactionsById(
            @PathVariable String transactionId) throws IOException {

        List<Map<String, Object>> matches = new ArrayList<>();

        for (Map<String, Object> transaction : readTransactions()) {
            String savedId = (String) transaction.get("transactionId");

            if (savedId.trim().equalsIgnoreCase(transactionId.trim())) {
                matches.add(transaction);
            }
        }

        if (matches.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No transaction found with ID: " + transactionId);
        }

        return matches;
    }

    private List<Map<String, Object>> readTransactions() throws IOException {
        if (!Files.exists(HISTORY_FILE)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "transaction-history.csv was not found at "
                            + HISTORY_FILE.toAbsolutePath().normalize());
        }

        List<String> lines =
                Files.readAllLines(HISTORY_FILE, StandardCharsets.UTF_8);

        List<Map<String, Object>> transactions = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);

            if (line.trim().isEmpty()) {
                continue;
            }

            List<String> fields = parseCsvLine(line);

            if (fields.size() != 5 && fields.size() != 6) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid transaction row in transaction-history.csv "
                                + "at line " + (i + 1));
            }

            try {
                Map<String, Object> transaction = new LinkedHashMap<>();
                transaction.put("transactionId", fields.get(0));
                transaction.put("senderAccount", fields.get(1));
                transaction.put("receiverAccount", fields.get(2));
                transaction.put("amount", Double.parseDouble(fields.get(3)));
                transaction.put("status", fields.get(4));
                transaction.put(
                        "timestamp",
                        fields.size() == 6 && !fields.get(5).trim().isEmpty()
                                ? fields.get(5)
                                : "Not recorded");

                transactions.add(transaction);

            } catch (NumberFormatException e) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid transaction amount in transaction-history.csv "
                                + "at line " + (i + 1),
                        e);
            }
        }

        return transactions;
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
}