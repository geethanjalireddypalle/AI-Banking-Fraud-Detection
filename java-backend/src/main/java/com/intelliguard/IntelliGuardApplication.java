package com.intelliguard;

import com.intelliguard.model.Account;
import com.intelliguard.service.TransactionService;
import java.util.Scanner;

public class IntelliGuardApplication {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        Account sender =
                new Account("IG1001", "Geethanjali", 100000);

        Account receiver =
                new Account("IG1002", "Customer2", 10000);

        TransactionService service = new TransactionService();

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
                        service.transfer(
                                sender, receiver, transactionId, amount);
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