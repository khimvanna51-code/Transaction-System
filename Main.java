package com.transaction;

import com.transaction.model.Account;
import com.transaction.service.TransactionService;
import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static Account myAccount;
    static TransactionService service = new TransactionService();
    
    public static void main(String[] args) {
        System.out.println("\nTRANSACTION SYSTEM");
        System.out.println("========================\n");
        
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        
        System.out.print("Initial balance: $");
        double balance = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Create password: ");
        String password = scanner.nextLine();
        
        myAccount = new Account(name, balance, password);
        System.out.println("\nAccount created!");
        myAccount.displayInfo();
        
        while (true) {
            System.out.println("\n+--------------------+");
            System.out.println("| 1. Send Money      |");
            System.out.println("| 2. Receive Money   |");
            System.out.println("| 3. History         |");
            System.out.println("| 4. Summary         |");
            System.out.println("| 5. Exit            |");
            System.out.println("+--------------------+");
            System.out.print("Choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                System.out.print("Send to: ");
                String to = scanner.nextLine();
                System.out.print("Amount: $");
                double amount = scanner.nextDouble();
                scanner.nextLine();
                System.out.print("Note: ");
                String note = scanner.nextLine();
                System.out.print("Password: ");
                String pwd = scanner.nextLine();
                
                service.sendMoney(myAccount, to, amount, note, pwd);
                System.out.println("New balance: $" + myAccount.getBalance());
                
            } else if (choice == 2) {
                System.out.print("From: ");
                String from = scanner.nextLine();
                System.out.print("Amount: $");
                double amount = scanner.nextDouble();
                scanner.nextLine();
                System.out.print("Note: ");
                String note = scanner.nextLine();
                
                service.receiveMoney(myAccount, from, amount, note);
                System.out.println("New balance: $" + myAccount.getBalance());
                
            } else if (choice == 3) {
                service.showHistory();
                
            } else if (choice == 4) {
                service.showSummary();
                myAccount.displayInfo();
                
            } else if (choice == 5) {
                System.out.println("Goodbye!");
                break;
                
            } else {
                System.out.println("Invalid choice!");
            }
        }
        scanner.close();
    }
}