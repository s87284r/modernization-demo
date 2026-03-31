package com.modernization.account.service;

import com.modernization.account.model.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Account service for managing bank account operations.
 * Migrated from .NET Core AccountService class.
 */
@Service
public class AccountService {
    
    /**
     * Simulated bank account data
     * Corresponds to the .NET Core _accounts dictionary
     */
    private static final Map<String, BigDecimal> accounts = new HashMap<>();
    
    static {
        // Initialize with the same data as .NET Core version
        accounts.put("ACC001", new BigDecimal("50000.00"));   // 張先生的帳戶
        accounts.put("ACC002", new BigDecimal("120000.00"));  // 李小姐的帳戶
        accounts.put("ACC003", new BigDecimal("8500.50"));    // 王先生的帳戶
    }
    
    /**
     * Get account balance.
     * Corresponds to .NET Core GetBalance() method.
     * 
     * @param accountId Account ID
     * @return Account balance, or BigDecimal.ZERO if account doesn't exist
     */
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    /**
     * Check if account exists.
     * Corresponds to .NET Core AccountExists() method.
     * 
     * @param accountId Account ID
     * @return true if account exists, false otherwise
     */
    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }
    
    /**
     * Get recent transactions for an account.
     * Corresponds to .NET Core GetRecentTransactions() method.
     * Returns simulated transaction records (from newest to oldest).
     * 
     * @param accountId Account ID
     * @return List of transactions
     */
    public List<Transaction> getRecentTransactions(String accountId) {
        BigDecimal currentBalance = getBalance(accountId);
        
        List<Transaction> transactions = new ArrayList<>();
        
        // Transaction 1: ATM withdrawal (most recent)
        transactions.add(Transaction.builder()
                .date(LocalDateTime.now().minusDays(1))
                .amount(new BigDecimal("-500"))
                .description("ATM 提款")
                .balance(currentBalance)  // 交易後餘額：50000
                .build());
        
        // Transaction 2: Salary deposit
        transactions.add(Transaction.builder()
                .date(LocalDateTime.now().minusDays(2))
                .amount(new BigDecimal("3000"))
                .description("薪資入帳")
                .balance(currentBalance.add(new BigDecimal("500")))  // 交易後餘額：50500
                .build());
        
        // Transaction 3: Credit card payment (oldest)
        transactions.add(Transaction.builder()
                .date(LocalDateTime.now().minusDays(5))
                .amount(new BigDecimal("-1200"))
                .description("信用卡繳費")
                .balance(currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000")))  // 交易後餘額：47500
                .build());
        
        return transactions;
    }
}
