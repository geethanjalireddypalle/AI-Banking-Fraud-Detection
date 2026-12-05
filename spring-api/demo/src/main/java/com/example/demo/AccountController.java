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
public class AccountController {

    private static final Path ACCOUNTS_FILE =
            Paths.get("..", "..", "accounts.csv");

    @GetMapping("/api/accounts")
    public List<Map<String, Object>> getAccounts() throws IOException {
        return readAccounts();
    }

    @GetMapping("/api/accounts/{accountNumber}")
    public Map<String, Object> getAccount(
            @PathVariable String accountNumber) throws IOException {

        for (Map<String, Object> account : readAccounts()) {
            String savedAccountNumber =
                    (String) account.get("accountNumber");

            if (savedAccountNumber.equalsIgnoreCase(accountNumber.trim())) {
                return account;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Account not found: " + accountNumber);
    }

    private List<Map<String, Object>> readAccounts() throws IOException {
        if (!Files.exists(ACCOUNTS_FILE)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "accounts.csv was not found at "
                            + ACCOUNTS_FILE.toAbsolutePath().normalize());
        }

        List<String> lines =
                Files.readAllLines(ACCOUNTS_FILE, StandardCharsets.UTF_8);

        List<Map<String, Object>> accounts = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);

            if (line.trim().isEmpty()) {
                continue;
            }

            List<String> fields = parseCsvLine(line);

            if (fields.size() != 3) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid account row in accounts.csv at line "
                                + (i + 1));
            }

            try {
                Map<String, Object> account = new LinkedHashMap<>();
                account.put("accountNumber", fields.get(0));
                account.put("accountHolderName", fields.get(1));
                account.put("balance", Double.parseDouble(fields.get(2)));
                accounts.add(account);
            } catch (NumberFormatException e) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid account balance in accounts.csv at line "
                                + (i + 1),
                        e);
            }
        }

        return accounts;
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