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

        } catch (IOException e) {
            System.out.println("Could not load accounts: " + e.getMessage());
            return;
        }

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
            System.out.println("5. Create an account");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    makeTransfer(scanner, accounts, service);
                    break;

                case "2":
                    service.displayTransactionHistory();
                    break;

                case "3":
                    service.displayTransactionSummary();
                    break;

                case "4":
                    displayAccounts(accounts);
                    break;

                case "5":
                    createAccount(scanner, accounts);
                    break;

                case "0":
                    running = false;
                    System.out.println("Exiting IntelliGuard.");
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Enter 1, 2, 3, 4, 5, or 0.");
            }
        }

        scanner.close();
    }

    private static void makeTransfer(Scanner scanner,
                                     List<Account> accounts,
                                     TransactionService service) {

        if (accounts.size() < 2) {
            System.out.println(
                    "Create at least two accounts before making a transfer.");
            return;
        }

        displayAccounts(accounts);

        System.out.print("Enter sender account number: ");
        String senderNumber = scanner.nextLine().trim();
        Account sender = findAccount(accounts, senderNumber);

        if (sender == null) {
            System.out.println("Sender account was not found.");
            return;
        }

        System.out.print("Enter receiver account number: ");
        String receiverNumber = scanner.nextLine().trim();
        Account receiver = findAccount(accounts, receiverNumber);

        if (receiver == null) {
            System.out.println("Receiver account was not found.");
            return;
        }

        System.out.print("Enter transaction ID: ");
        String transactionId = scanner.nextLine();

        System.out.print("Enter transfer amount: Rs. ");
        String amountInput = scanner.nextLine().trim();

        try {
            double amount = Double.parseDouble(amountInput);

            boolean successful =
                    service.transfer(sender, receiver, transactionId, amount);

            if (successful) {
                try {
                    AccountStore.saveAccounts(accounts);
                    System.out.println(
                            "Updated balances saved to accounts.csv.");
                } catch (IOException e) {
                    System.out.println(
                            "Warning: transfer succeeded, but balances could "
                                    + "not be saved: " + e.getMessage());
                }
            }

        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid amount. Enter a number, such as 2500.");
        }
    }

    private static void createAccount(Scanner scanner,
                                      List<Account> accounts) {

        System.out.print("Enter new account number: ");
        String accountNumber = scanner.nextLine().trim();

        if (accountNumber.isEmpty()) {
            System.out.println("Account number cannot be blank.");
            return;
        }

        if (findAccount(accounts, accountNumber) != null) {
            System.out.println("That account number already exists.");
            return;
        }

        System.out.print("Enter account holder name: ");
        String accountHolderName = scanner.nextLine().trim();

        System.out.print("Enter opening balance: Rs. ");
        String balanceInput = scanner.nextLine().trim();

        try {
            double openingBalance = Double.parseDouble(balanceInput);

            Account newAccount = new Account(
                    accountNumber,
                    accountHolderName,
                    openingBalance
            );

            accounts.add(newAccount);

            try {
                AccountStore.saveAccounts(accounts);
                System.out.println("Account created and saved.");
            } catch (IOException e) {
                accounts.remove(newAccount);
                System.out.println(
                        "Could not save the new account: " + e.getMessage());
            }

        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid balance. Enter a number, such as 5000.");
        } catch (IllegalArgumentException e) {
            System.out.println("Account not created: " + e.getMessage());
        }
    }

    private static Account findAccount(List<Account> accounts,
                                       String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber()
                    .equalsIgnoreCase(accountNumber)) {
                return account;
            }
        }

        return null;
    }

    private static void displayAccounts(List<Account> accounts) {
        System.out.println("\n--- Account balances ---");

        for (Account account : accounts) {
            account.displayAccountDetails();
            System.out.println("------------------------------");
        }
    }
}