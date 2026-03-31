package com.modernization.account.controller;

import com.modernization.account.model.BalanceResponse;
import com.modernization.account.model.ErrorResponse;
import com.modernization.account.model.Transaction;
import com.modernization.account.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST API Controller for account operations.
 * Migrated from .NET Core AccountController class.
 * 
 * Provides endpoints for:
 * - GET /api/account/{accountId}/balance - Query account balance
 * - GET /api/account/{accountId}/transactions - Query transaction history
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private final AccountService accountService;
    
    /**
     * Constructor injection for AccountService.
     * Corresponds to .NET Core constructor injection.
     * 
     * @param accountService Account service instance
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * Get account balance.
     * Corresponds to .NET Core GetBalance() endpoint.
     * 
     * Endpoint: GET /api/account/{accountId}/balance
     * 
     * @param accountId Account ID
     * @return ResponseEntity with BalanceResponse or ErrorResponse
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // Check if account exists first
        if (!accountService.accountExists(accountId)) {
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .error("帳戶不存在")
                    .accountId(accountId)
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        BigDecimal balance = accountService.getBalance(accountId);
        BalanceResponse response = BalanceResponse.builder()
                .accountId(accountId)
                .balance(balance)
                .currency("TWD")
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get account transactions.
     * Corresponds to .NET Core GetTransactions() endpoint.
     * 
     * Endpoint: GET /api/account/{accountId}/transactions
     * 
     * @param accountId Account ID
     * @return ResponseEntity with List of Transactions or ErrorResponse
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // Check if account exists
        if (!accountService.accountExists(accountId)) {
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .error("帳戶不存在")
                    .accountId(accountId)
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}
