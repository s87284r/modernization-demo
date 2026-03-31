package com.modernization.account.service;

import com.modernization.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AccountService.
 * Tests business logic and data operations.
 */
class AccountServiceTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }
    
    /**
     * Test getBalance() with existing account ACC001
     */
    @Test
    void testGetBalance_ExistingAccount_ACC001() {
        BigDecimal balance = accountService.getBalance("ACC001");
        assertEquals(new BigDecimal("50000.00"), balance);
    }
    
    /**
     * Test getBalance() with existing account ACC002
     */
    @Test
    void testGetBalance_ExistingAccount_ACC002() {
        BigDecimal balance = accountService.getBalance("ACC002");
        assertEquals(new BigDecimal("120000.00"), balance);
    }
    
    /**
     * Test getBalance() with existing account ACC003
     */
    @Test
    void testGetBalance_ExistingAccount_ACC003() {
        BigDecimal balance = accountService.getBalance("ACC003");
        assertEquals(new BigDecimal("8500.50"), balance);
    }
    
    /**
     * Test getBalance() with non-existing account
     * Should return BigDecimal.ZERO
     */
    @Test
    void testGetBalance_NonExistingAccount() {
        BigDecimal balance = accountService.getBalance("ACC999");
        assertEquals(BigDecimal.ZERO, balance);
    }
    
    /**
     * Test getBalance() with null account ID
     * Should return BigDecimal.ZERO
     */
    @Test
    void testGetBalance_NullAccountId() {
        BigDecimal balance = accountService.getBalance(null);
        assertEquals(BigDecimal.ZERO, balance);
    }
    
    /**
     * Test accountExists() with existing account
     */
    @Test
    void testAccountExists_ExistingAccount() {
        assertTrue(accountService.accountExists("ACC001"));
        assertTrue(accountService.accountExists("ACC002"));
        assertTrue(accountService.accountExists("ACC003"));
    }
    
    /**
     * Test accountExists() with non-existing account
     */
    @Test
    void testAccountExists_NonExistingAccount() {
        assertFalse(accountService.accountExists("ACC999"));
    }
    
    /**
     * Test accountExists() with null account ID
     */
    @Test
    void testAccountExists_NullAccountId() {
        assertFalse(accountService.accountExists(null));
    }
    
    /**
     * Test getRecentTransactions() returns correct number of transactions
     */
    @Test
    void testGetRecentTransactions_ReturnsThreeTransactions() {
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        assertNotNull(transactions);
        assertEquals(3, transactions.size());
    }
    
    /**
     * Test getRecentTransactions() returns transactions in correct order (newest first)
     */
    @Test
    void testGetRecentTransactions_OrderedByDateDescending() {
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // First transaction should be the most recent (1 day ago)
        assertEquals("ATM 提款", transactions.get(0).getDescription());
        assertEquals(new BigDecimal("-500"), transactions.get(0).getAmount());
        
        // Second transaction (2 days ago)
        assertEquals("薪資入帳", transactions.get(1).getDescription());
        assertEquals(new BigDecimal("3000"), transactions.get(1).getAmount());
        
        // Third transaction (5 days ago)
        assertEquals("信用卡繳費", transactions.get(2).getDescription());
        assertEquals(new BigDecimal("-1200"), transactions.get(2).getAmount());
    }
    
    /**
     * Test getRecentTransactions() returns correct balance for each transaction
     */
    @Test
    void testGetRecentTransactions_CorrectBalances() {
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        BigDecimal currentBalance = accountService.getBalance("ACC001");
        
        // First transaction balance should equal current balance
        assertEquals(currentBalance, transactions.get(0).getBalance());
        
        // Second transaction balance
        assertEquals(currentBalance.add(new BigDecimal("500")), transactions.get(1).getBalance());
        
        // Third transaction balance
        assertEquals(currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000")), 
                     transactions.get(2).getBalance());
    }
    
    /**
     * Test getRecentTransactions() with different account
     */
    @Test
    void testGetRecentTransactions_DifferentAccount() {
        List<Transaction> transactions = accountService.getRecentTransactions("ACC002");
        assertNotNull(transactions);
        assertEquals(3, transactions.size());
        
        // Verify balance is based on ACC002's balance
        BigDecimal acc002Balance = accountService.getBalance("ACC002");
        assertEquals(acc002Balance, transactions.get(0).getBalance());
    }
    
    /**
     * Test getRecentTransactions() all transactions have required fields
     */
    @Test
    void testGetRecentTransactions_AllFieldsPresent() {
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        for (Transaction transaction : transactions) {
            assertNotNull(transaction.getDate(), "Transaction date should not be null");
            assertNotNull(transaction.getAmount(), "Transaction amount should not be null");
            assertNotNull(transaction.getDescription(), "Transaction description should not be null");
            assertNotNull(transaction.getBalance(), "Transaction balance should not be null");
            assertFalse(transaction.getDescription().isEmpty(), "Transaction description should not be empty");
        }
    }
}
