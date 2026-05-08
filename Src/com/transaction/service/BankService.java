package com.transaction.service;

import com.transaction.model.*;
import java.util.*;

public class BankService {
    // Private collections - encapsulation
    private Map<String, Customer> customerDatabase;     // HashMap for fast login
    private Map<String, List<Transaction>> transactionHistory;  // Each customer's history
    private List<MoneyRequest> moneyRequests;          // Pending/completed requests
    private Customer currentLoggedInCustomer;
    
    // Constructor
    public BankService() {
        this.customerDatabase = new HashMap<>();
        this.transactionHistory = new HashMap<>();
        this.moneyRequests = new ArrayList<>();
        this.currentLoggedInCustomer = null;
    }
    
    // ========== CUSTOMER MANAGEMENT ==========
    
    public boolean registerCustomer(String username, String fullName, String phoneNumber, 
                                     double initialDeposit, String password) {
        // Validate
        if (customerDatabase.containsKey(username)) {
            System.out.println("❌ Username already exists!");
            return false;
        }
        if (!phoneNumber.matches("\\d{9,12}")) {
            System.out.println("❌ Invalid phone number!");
            return false;
        }
        if (initialDeposit < 0) {
            System.out.println("❌ Initial deposit cannot be negative!");
            return false;
        }
        if (password == null || password.length() < 4) {
            System.out.println("❌ Password must be at least 4 characters!");
            return false;
        }
        
        Customer newCustomer = new Customer(username, fullName, phoneNumber, initialDeposit, password);
        customerDatabase.put(username, newCustomer);
        transactionHistory.put(username, new ArrayList<>());
        
        System.out.println("\n✅ ACCOUNT OPENED SUCCESSFULLY!");
        System.out.println("   Account Number: " + newCustomer.getAccountNumber());
        System.out.println("   Username: " + username);
        System.out.printf("   Initial Balance: $%,.2f%n", initialDeposit);
        return true;
    }
    
    public boolean login(String username, String password) {
        Customer customer = customerDatabase.get(username);  // HashMap O(1) lookup!
        if (customer == null) {
            System.out.println("❌ Username not found!");
            return false;
        }
        if (customer.verifyPassword(password)) {
            currentLoggedInCustomer = customer;
            System.out.println("\n✅ Welcome back, " + customer.getFullName() + "!");
            return true;
        } else {
            System.out.println("❌ Incorrect password!");
            return false;
        }
    }
    
    public void logout() {
        if (currentLoggedInCustomer != null) {
            System.out.println("\n✅ Goodbye, " + currentLoggedInCustomer.getFullName() + "!");
            currentLoggedInCustomer = null;
        }
    }
    
    public Customer getCurrentCustomer() {
        return currentLoggedInCustomer;
    }
    
    public boolean isLoggedIn() {
        return currentLoggedInCustomer != null;
    }
    
    // ========== MONEY TRANSFER (SEND) ==========
    
    public boolean sendMoney(String toUsername, double amount, String description) {
        // Validation
        if (currentLoggedInCustomer == null) {
            System.out.println("❌ Please login first!");
            return false;
        }
        if (currentLoggedInCustomer.getUsername().equals(toUsername)) {
            System.out.println("❌ Cannot send money to yourself!");
            return false;
        }
        
        Customer recipient = customerDatabase.get(toUsername);
        if (recipient == null) {
            System.out.println("❌ Recipient '" + toUsername + "' not found!");
            return false;
        }
        if (amount <= 0) {
            System.out.println("❌ Amount must be greater than $0!");
            return false;
        }
        
        // Withdraw from sender
        boolean success = currentLoggedInCustomer.withdraw(amount);
        if (!success) {
            System.out.printf("❌ Insufficient balance! Your balance: $%,.2f%n", 
                currentLoggedInCustomer.getBalance());
            return false;
        }
        
        // Deposit to recipient
        recipient.deposit(amount);
        
        // Create TRANSACTION only AFTER successful transfer
        Transaction senderTx = new Transaction(currentLoggedInCustomer, recipient, 
            amount, description, TransactionType.SEND);
        Transaction recipientTx = new Transaction(currentLoggedInCustomer, recipient, 
            amount, description, TransactionType.RECEIVE);
        
        // Add to history
        transactionHistory.get(currentLoggedInCustomer.getUsername()).add(senderTx);
        transactionHistory.get(recipient.getUsername()).add(recipientTx);
        
        // Receipt
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│           TRANSACTION RECEIPT           │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│ Amount:      $%,.2f%n", amount);
        System.out.println("│ From:        " + currentLoggedInCustomer.getFullName());
        System.out.println("│ To:          " + recipient.getFullName());
        System.out.println("│ Description: " + description);
        System.out.println("│ Status:      ✅ COMPLETED");
        System.out.printf("│ New Balance: $%,.2f%n", currentLoggedInCustomer.getBalance());
        System.out.println("└─────────────────────────────────────────┘");
        return true;
    }
    
    // ========== MONEY REQUEST ==========
    
    public void requestMoney(String fromUsername, double amount, String reason) {
        if (currentLoggedInCustomer == null) {
            System.out.println("❌ Please login first!");
            return;
        }
        if (currentLoggedInCustomer.getUsername().equals(fromUsername)) {
            System.out.println("❌ Cannot request money from yourself!");
            return;
        }
        
        Customer target = customerDatabase.get(fromUsername);
        if (target == null) {
            System.out.println("❌ User '" + fromUsername + "' not found!");
            return;
        }
        if (amount <= 0) {
            System.out.println("❌ Amount must be greater than $0!");
            return;
        }
        
        // Create MoneyRequest object
        MoneyRequest request = new MoneyRequest(currentLoggedInCustomer, target, amount, reason);
        moneyRequests.add(request);
        
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│           MONEY REQUEST SENT            │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│ Requested:   $%,.2f%n", amount);
        System.out.println("│ From:        " + target.getFullName());
        System.out.println("│ To:          " + currentLoggedInCustomer.getFullName());
        System.out.println("│ Reason:      " + reason);
        System.out.println("│ Request ID:  " + request.getRequestId());
        System.out.println("│ Status:      ⏳ PENDING");
        System.out.println("└─────────────────────────────────────────┘");
    }
    
    public void showPendingRequests() {
        boolean found = false;
        System.out.println("\n=== PENDING MONEY REQUESTS ===");
        for (MoneyRequest req : moneyRequests) {
            if (req.getStatus() == MoneyRequest.RequestStatus.PENDING) {
                req.displayInfo();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No pending requests.");
        }
    }
    
    public void approveRequest(int requestId) {
        for (MoneyRequest req : moneyRequests) {
            if (req.getRequestId() == requestId) {
                if (req.getTarget().equals(currentLoggedInCustomer)) {
                    boolean approved = req.approve();
                    if (approved) {
                        // Record transaction after approval
                        Transaction tx = new Transaction(req.getTarget(), req.getRequester(),
                            req.getAmount(), "REQUEST APPROVED: " + req.getReason(), TransactionType.SEND);
                        transactionHistory.get(req.getTarget().getUsername()).add(tx);
                        transactionHistory.get(req.getRequester().getUsername()).add(
                            new Transaction(req.getTarget(), req.getRequester(), req.getAmount(),
                            "REQUEST FULFILLED: " + req.getReason(), TransactionType.RECEIVE));
                        System.out.println("✅ Request #" + requestId + " approved!");
                    }
                } else {
                    System.out.println("❌ You cannot approve this request!");
                }
                return;
            }
        }
        System.out.println("❌ Request #" + requestId + " not found!");
    }
    
    public void rejectRequest(int requestId) {
        for (MoneyRequest req : moneyRequests) {
            if (req.getRequestId() == requestId) {
                if (req.getTarget().equals(currentLoggedInCustomer)) {
                    req.reject();
                } else {
                    System.out.println("❌ You cannot reject this request!");
                }
                return;
            }
        }
        System.out.println("❌ Request #" + requestId + " not found!");
    }
    
    // ========== VIEW FUNCTIONS ==========
    
    public void checkBalance() {
        if (currentLoggedInCustomer == null) {
            System.out.println("❌ Please login first!");
            return;
        }
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│              CURRENT BALANCE             │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│ Account: %s%n", currentLoggedInCustomer.getAccountNumber());
        System.out.printf("│ Balance: $%,.2f%n", currentLoggedInCustomer.getBalance());
        System.out.println("└─────────────────────────────────────────┘");
    }
    
    public void showTransactionHistory() {
        if (currentLoggedInCustomer == null) {
            System.out.println("❌ Please login first!");
            return;
        }
        
        List<Transaction> myHistory = transactionHistory.get(currentLoggedInCustomer.getUsername());
        if (myHistory == null || myHistory.isEmpty()) {
            System.out.println("\n📭 No transactions yet.");
            return;
        }
        
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                      YOUR TRANSACTION HISTORY                     ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
        for (Transaction t : myHistory) {
            System.out.println(t);
        }
    }
    
    public void showAllCustomers() {
        if (customerDatabase.isEmpty()) {
            System.out.println("📭 No customers registered.");
            return;
        }
        System.out.println("\n=== ALL BANK CUSTOMERS (" + customerDatabase.size() + " customers) ===");
        for (Customer c : customerDatabase.values()) {
            c.displayInfo();
        }
        System.out.println("\n📊 Static counter - Next Account Number: " + Customer.getNextAccountNum());
    }
    
    public void showStatistics() {
        System.out.println("\n=== BANK STATISTICS ===");
        System.out.println("Total Customers: " + customerDatabase.size());
        System.out.println("Next Account Number: " + Customer.getNextAccountNum());
        System.out.println("Next Transaction ID: " + Transaction.getNextId());
        System.out.println("Money Requests: " + moneyRequests.size());
    }
}