package com.transaction.model;

public class Customer {
    // Private static counter - shared by ALL customers
    private static int nextAccountNum = 1001;
    
    // Private instance fields - encapsulation
    private final String accountNumber;
    private String username;
    private String fullName;
    private String phoneNumber;
    private double balance;
    private String password;
    
    // Constructor
    public Customer(String username, String fullName, String phoneNumber, double initialBalance, String password) {
        this.accountNumber = "ACC" + nextAccountNum++;
        this.username = username;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.balance = initialBalance;
        this.password = password;
    }
    
    // Getters (Accessor methods)
    public String getAccountNumber() { return accountNumber; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public double getBalance() { return balance; }
    
    // NEW: getAccount() method - returns the current customer object
    public Customer getAccount() {
        return this;
    }
    
    // Setters (Mutator methods) with validation
    public void setFullName(String fullName) {
        if (fullName != null && !fullName.isEmpty()) {
            this.fullName = fullName;
        }
    }
    
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber != null && phoneNumber.matches("\\d{9,12}")) {
            this.phoneNumber = phoneNumber;
        }
    }
    
    // Password method - NO getter for security!
    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
    
    public void changePassword(String oldPassword, String newPassword) {
        if (verifyPassword(oldPassword)) {
            if (newPassword != null && newPassword.length() >= 4) {
                this.password = newPassword;
                System.out.println("✅ Password changed successfully!");
            } else {
                System.out.println("❌ Password must be at least 4 characters!");
            }
        } else {
            System.out.println("❌ Current password is incorrect!");
        }
    }
    
    // Balance methods - controlled updates
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
    
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }
    
    // Static method to get next account number
    public static int getNextAccountNum() {
        return nextAccountNum;
    }
    
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────┐");
        System.out.println("│         CUSTOMER INFORMATION        │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│ Account: " + accountNumber);
        System.out.println("│ Username: " + username);
        System.out.println("│ Name: " + fullName);
        System.out.println("│ Phone: " + phoneNumber);
        System.out.printf("│ Balance: $%,.2f%n", balance);
        System.out.println("└─────────────────────────────────────┘");
    }
}