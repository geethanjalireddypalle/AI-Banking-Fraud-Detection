package com.intelliguard;

import com.intelliguard.model.Account;
import com.intelliguard.service.AccountStore;
import com.intelliguard.service.TransactionService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class IntelliGuardApplication {

    public static void main(String[] args) {

        List<Account> accounts;

        try {
            accounts = AccountStore.loadAccounts();

            if (accounts.isEmpty()) {
                accounts = new ArrayList<>();
                accounts.add(new Account(
                        "IG1001", "Geethanjali", 100000));
                accounts.add(new Account(
                        "IG1002", "Customer2", 10000));

                AccountStore.saveAccounts(accounts);
                System.out.println(
                        "Created initial accounts in accounts.csv.");
            }

            if (accounts.size() < 2) {
                System.out.println(
                        "Startup stopped: accounts.csv must contain at least "
                                + "two accounts.");
                return;
            }

        } catch (IOException e) {
            System.out.println("Could not load accounts: " + e.getMessage());
            return;
        }

        Account sender = accounts.get(0);
        Account receiver = accounts.get(1);

        TransactionService service = new TransactionService();
        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        System.out.println("===== INTELLIGUARD FRAUD DETECTION =====");

        while (running) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Make a transfer");
            System.out.println("2. View all saved transaction history");
            System.out.println("3. View this session's transaction summary");
            System.out.println("4. View account balances");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter transaction ID: ");
                    String transactionId = scanner.nextLine();

                    System.out.print("Enter transfer amount: Rs. ");
                    String amountInput = scanner.nextLine().trim();

                    try {
                        double amount = Double.parseDouble(amountInput);

                        boolean successful = service.transfer(
                                sender, receiver, transactionId, amount);

                        if (successful) {
                            try {
                                AccountStore.saveAccounts(accounts);
                                System.out.println(
                                        "Updated balances saved to accounts.csv.");
                            } catch (IOException e) {
                                System.out.println(
                                        "Warning: transfer succeeded, but "
                                                + "balances could not be saved: "
                                                + e.getMessage());
                            }
                        }

                    } catch (NumberFormatException e) {
                        System.out.println(
                                "Invalid amount. Enter a number, such as 2500.");
                    }
                    break;

                case "2":
                    service.displayTransactionHistory();
                    break;

                case "3":
                    service.displayTransactionSummary();
                    break;

                case "4":
                    System.out.println("\n--- Account balances ---");
                    sender.displayAccountDetails();
                    receiver.displayAccountDetails();
                    break;

                case "0":
                    running = false;
                    System.out.println("Exiting IntelliGuard.");
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Enter 1, 2, 3, 4, or 0.");
            }
        }

        scanner.close();
    }
}