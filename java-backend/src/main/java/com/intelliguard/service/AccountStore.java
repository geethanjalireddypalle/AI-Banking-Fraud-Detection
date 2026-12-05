package com.intelliguard.service;

import com.intelliguard.model.Account;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class AccountStore {

    private static final Path ACCOUNTS_FILE = Paths.get("accounts.csv");

    public static List<Account> loadAccounts() throws IOException {
        List<Account> accounts = new ArrayList<>();

        if (!Files.exists(ACCOUNTS_FILE)) {
            return accounts;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                ACCOUNTS_FILE, StandardCharsets.UTF_8)) {

            String line;
            boolean firstLine = true;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);

                if (fields.size() != 3) {
                    throw new IOException(
                            "Invalid account row at line " + lineNumber + ".");
                }

                try {
                    String accountNumber = fields.get(0);
                    String accountHolderName = fields.get(1);
                    double balance = Double.parseDouble(fields.get(2));

                    accounts.add(new Account(
                            accountNumber,
                            accountHolderName,
                            balance
                    ));
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                            "Invalid account data at line " + lineNumber
                                    + ": " + e.getMessage(),
                            e
                    );
                }
            }
        }

        if (accounts.isEmpty()) {
            throw new IOException(
                    "accounts.csv exists but contains no account records.");
        }

        return accounts;
    }

    public static void saveAccounts(List<Account> accounts)
            throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                ACCOUNTS_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            writer.write("accountNumber,accountHolderName,balance");
            writer.newLine();

            for (Account account : accounts) {
                writer.write(csv(account.getAccountNumber()));
                writer.write(",");
                writer.write(csv(account.getAccountHolderName()));
                writer.write(",");
                writer.write(Double.toString(account.getBalance()));
                writer.newLine();
            }
        }
    }

    private static List<String> parseCsvLine(String line) {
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

    private static String csv(String value) {
        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}