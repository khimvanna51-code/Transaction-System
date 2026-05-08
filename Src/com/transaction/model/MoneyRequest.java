package com.transaction.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MoneyRequest {
    // Request status enum (inner class)
    public enum RequestStatus {
        PENDING, APPROVED, REJECTED, PAID
    }
    
    private static int nextRequestId = 5001;
    
    private final int requestId;
    private final Customer requester;    // Who asks for money
    private final Customer target;        // Who is asked to send
    private final double amount;
    private final String reason;
    private final String timestamp;
    private RequestStatus status;
    
    // Constructor
    public MoneyRequest(Customer requester, Customer target, double amount, String reason) {
        this.requestId = nextRequestId++;
        this.requester = requester;
        this.target = target;
        this.amount = amount;
        this.reason = reason;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.status = RequestStatus.PENDING;
    }
    
    // Getters
    public int getRequestId() { return requestId; }
    public Customer getRequester() { return requester; }
    public Customer getTarget() { return target; }
    public double getAmount() { return amount; }
    public String getReason() { return reason; }
    public String getTimestamp() { return timestamp; }
    public RequestStatus getStatus() { return status; }
    
    // Approve request - creates transaction
    public boolean approve() {
        if (status == RequestStatus.PENDING) {
            if (target.withdraw(amount)) {
                requester.deposit(amount);
                status = RequestStatus.APPROVED;
                return true;
            } else {
                status = RequestStatus.REJECTED;
                System.out.println("❌ Target has insufficient balance!");
                return false;
            }
        }
        return false;
    }
    
    public void reject() {
        if (status == RequestStatus.PENDING) {
            status = RequestStatus.REJECTED;
            System.out.println("❌ Request #" + requestId + " rejected.");
        }
    }
    
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────┐");
        System.out.println("│         MONEY REQUEST #" + requestId + "              │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│ From: " + requester.getUsername());
        System.out.println("│ To: " + target.getUsername());
        System.out.printf("│ Amount: $%,.2f%n", amount);
        System.out.println("│ Reason: " + reason);
        System.out.println("│ Status: " + status);
        System.out.println("│ Time: " + timestamp);
        System.out.println("└─────────────────────────────────────┘");
    }
}