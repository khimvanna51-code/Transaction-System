package com.transaction.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    // Private static counter
    private static int nextId = 1001;
    
    // Immutable transaction fields
    private final int transactionId;
    private final Customer fromCustomer;  // ✅ Object reference, not String!
    private final Customer toCustomer;    // ✅ Object reference, not String!
    private final double amount;
    private final String description;
    private final String timestamp;
    private final TransactionType type;   // ✅ Enum, not String!
    
    // Constructor
    public Transaction(Customer fromCustomer, Customer toCustomer, double amount, 
                       String description, TransactionType type) {
        this.transactionId = nextId++;
        this.fromCustomer = fromCustomer;
        this.toCustomer = toCustomer;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // Getters only - immutable transaction
    public int getTransactionId() { return transactionId; }
    public Customer getFromCustomer() { return fromCustomer; }
    public Customer getToCustomer() { return toCustomer; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getTimestamp() { return timestamp; }
    public TransactionType getType() { return type; }
    
    public static int getNextId() {
        return nextId;
    }
    
    @Override
    public String toString() {
        String direction = (type == TransactionType.SEND) ? "→" : "←";
        return String.format("📋 #%d | %s | $%,.2f | %s %s %s | %s", 
            transactionId, timestamp, amount, 
            fromCustomer.getUsername(), direction, toCustomer.getUsername(), description);
    }
}