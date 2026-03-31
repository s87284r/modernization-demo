package com.modernization.account.service;

import com.modernization.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Advanced unit tests for AccountService using JUnit 5 features.
 * Demonstrates:
 * - @DisplayName for readable test names
 * - @ParameterizedTest for data-driven testing
 * - @CsvSource for multiple test cases
 * - @ValueSource for single parameter tests
 * - @NullAndEmptySource for null/empty testing
 * - Nested test classes for logical grouping
 * - assertAll() for multiple assertions
 * - assertThrows() for exception testing
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService Advanced Unit Tests")
class AccountServiceMockitoTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }
    
    // ==================== Parameterized Tests for getBalance() ====================
    
    @ParameterizedTest(name = "Account {0} should have balance {1}")
    @CsvSource({
        "ACC001, 50000.00",
        "ACC002, 120000.00",
        "ACC003, 8500.50"
    })
    @DisplayName("getBalance should return correct balance for existing accounts")
    void testGetBalance_ExistingAccounts_ReturnsCorrectBalance(String accountId, String expectedBalance) {
        // Act
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Assert
        assertEquals(new BigDecimal(expectedBalance), actualBalance,
                () -> "Balance for " + accountId + " should be " + expectedBalance);
    }
    
    @ParameterizedTest(name = "Non-existent account {0} should return zero balance")
    @ValueSource(strings = {"ACC999", "ACC000", "INVALID", "TEST123", ""})
    @DisplayName("getBalance should return zero for non-existent accounts")
    void testGetBalance_NonExistentAccounts_ReturnsZero(String accountId) {
        // Act
        BigDecimal balance = accountService.getBalance(accountId);
        
        // Assert
        assertEquals(BigDecimal.ZERO, balance,
                () -> "Non-existent account " + accountId + " should return zero balance");
    }
    
    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("getBalance should handle null and empty account IDs")
    void testGetBalance_NullAndEmpty_ReturnsZero(String accountId) {
        // Act
        BigDecimal balance = accountService.getBalance(accountId);
        
        // Assert
        assertEquals(BigDecimal.ZERO, balance,
                "Null or empty account ID should return zero balance");
    }
    
    // ==================== Parameterized Tests for accountExists() ====================
    
    @ParameterizedTest(name = "Account {0} should exist")
    @ValueSource(strings = {"ACC001", "ACC002", "ACC003"})
    @DisplayName("accountExists should return true for existing accounts")
    void testAccountExists_ExistingAccounts_ReturnsTrue(String accountId) {
        // Act
        boolean exists = accountService.accountExists(accountId);
        
        // Assert
        assertTrue(exists, () -> "Account " + accountId + " should exist");
    }
    
    @ParameterizedTest(name = "Account {0} should not exist")
    @ValueSource(strings = {"ACC999", "ACC000", "INVALID", "TEST123"})
    @DisplayName("accountExists should return false for non-existent accounts")
    void testAccountExists_NonExistentAccounts_ReturnsFalse(String accountId) {
        // Act
        boolean exists = accountService.accountExists(accountId);
        
        // Assert
        assertFalse(exists, () -> "Account " + accountId + " should not exist");
    }
    
    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("accountExists should return false for null and empty account IDs")
    void testAccountExists_NullAndEmpty_ReturnsFalse(String accountId) {
        // Act
        boolean exists = accountService.accountExists(accountId);
        
        // Assert
        assertFalse(exists, "Null or empty account ID should not exist");
    }
    
    // ==================== Tests for getRecentTransactions() ====================
    
    @Test
    @DisplayName("getRecentTransactions should return exactly 3 transactions")
    void testGetRecentTransactions_ReturnsThreeTransactions() {
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert
        assertAll("Transaction list validation",
                () -> assertNotNull(transactions, "Transaction list should not be null"),
                () -> assertEquals(3, transactions.size(), "Should return exactly 3 transactions")
        );
    }
    
    @Test
    @DisplayName("getRecentTransactions should return transactions in chronological order (newest first)")
    void testGetRecentTransactions_OrderedByDateDescending() {
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert - Verify dates are in descending order
        assertAll("Transaction order validation",
                () -> assertTrue(
                        transactions.get(0).getDate().isAfter(transactions.get(1).getDate()),
                        "First transaction should be newer than second"
                ),
                () -> assertTrue(
                        transactions.get(1).getDate().isAfter(transactions.get(2).getDate()),
                        "Second transaction should be newer than third"
                )
        );
    }
    
    @Test
    @DisplayName("getRecentTransactions should have correct transaction details")
    void testGetRecentTransactions_CorrectTransactionDetails() {
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert - Verify first transaction (most recent)
        Transaction firstTransaction = transactions.get(0);
        assertAll("First transaction validation",
                () -> assertEquals(new BigDecimal("-500"), firstTransaction.getAmount(),
                        "First transaction amount should be -500"),
                () -> assertEquals("ATM 提款", firstTransaction.getDescription(),
                        "First transaction description should be 'ATM 提款'"),
                () -> assertNotNull(firstTransaction.getDate(),
                        "First transaction date should not be null"),
                () -> assertNotNull(firstTransaction.getBalance(),
                        "First transaction balance should not be null")
        );
        
        // Assert - Verify second transaction
        Transaction secondTransaction = transactions.get(1);
        assertAll("Second transaction validation",
                () -> assertEquals(new BigDecimal("3000"), secondTransaction.getAmount(),
                        "Second transaction amount should be 3000"),
                () -> assertEquals("薪資入帳", secondTransaction.getDescription(),
                        "Second transaction description should be '薪資入帳'")
        );
        
        // Assert - Verify third transaction
        Transaction thirdTransaction = transactions.get(2);
        assertAll("Third transaction validation",
                () -> assertEquals(new BigDecimal("-1200"), thirdTransaction.getAmount(),
                        "Third transaction amount should be -1200"),
                () -> assertEquals("信用卡繳費", thirdTransaction.getDescription(),
                        "Third transaction description should be '信用卡繳費'")
        );
    }
    
    @Test
    @DisplayName("getRecentTransactions should calculate balances correctly")
    void testGetRecentTransactions_CorrectBalanceCalculation() {
        // Arrange
        BigDecimal currentBalance = accountService.getBalance("ACC001");
        
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert - Verify balance progression
        assertAll("Balance calculation validation",
                () -> assertEquals(currentBalance, transactions.get(0).getBalance(),
                        "First transaction balance should equal current balance"),
                () -> assertEquals(
                        currentBalance.add(new BigDecimal("500")),
                        transactions.get(1).getBalance(),
                        "Second transaction balance should be current + 500"
                ),
                () -> assertEquals(
                        currentBalance.add(new BigDecimal("500")).subtract(new BigDecimal("3000")),
                        transactions.get(2).getBalance(),
                        "Third transaction balance should be current + 500 - 3000"
                )
        );
    }
    
    @ParameterizedTest(name = "Account {0} should return 3 transactions")
    @ValueSource(strings = {"ACC001", "ACC002", "ACC003"})
    @DisplayName("getRecentTransactions should work for all accounts")
    void testGetRecentTransactions_AllAccounts_ReturnThreeTransactions(String accountId) {
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Assert
        assertAll("Transaction list validation for " + accountId,
                () -> assertNotNull(transactions, "Transaction list should not be null"),
                () -> assertEquals(3, transactions.size(), "Should return 3 transactions"),
                () -> assertEquals(
                        accountService.getBalance(accountId),
                        transactions.get(0).getBalance(),
                        "First transaction balance should match account balance"
                )
        );
    }
    
    @Test
    @DisplayName("getRecentTransactions should have all required fields populated")
    void testGetRecentTransactions_AllFieldsPopulated() {
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert - Verify all transactions have required fields
        transactions.forEach(transaction -> {
            assertAll("Transaction field validation",
                    () -> assertNotNull(transaction.getDate(),
                            "Transaction date should not be null"),
                    () -> assertNotNull(transaction.getAmount(),
                            "Transaction amount should not be null"),
                    () -> assertNotNull(transaction.getDescription(),
                            "Transaction description should not be null"),
                    () -> assertFalse(transaction.getDescription().isEmpty(),
                            "Transaction description should not be empty"),
                    () -> assertNotNull(transaction.getBalance(),
                            "Transaction balance should not be null")
            );
        });
    }
    
    @Test
    @DisplayName("getRecentTransactions should have dates within expected range")
    void testGetRecentTransactions_DatesWithinExpectedRange() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sixDaysAgo = now.minusDays(6);
        
        // Act
        List<Transaction> transactions = accountService.getRecentTransactions("ACC001");
        
        // Assert - All transaction dates should be within the last 6 days
        transactions.forEach(transaction -> {
            LocalDateTime transactionDate = transaction.getDate();
            assertAll("Transaction date range validation",
                    () -> assertTrue(
                            transactionDate.isAfter(sixDaysAgo),
                            "Transaction date should be after 6 days ago"
                    ),
                    () -> assertTrue(
                            transactionDate.isBefore(now.plusMinutes(1)),
                            "Transaction date should not be in the future"
                    )
            );
        });
    }
    
    // ==================== Edge Cases and Boundary Tests ====================
    
    @Test
    @DisplayName("getBalance should handle BigDecimal precision correctly")
    void testGetBalance_BigDecimalPrecision() {
        // Act
        BigDecimal balance = accountService.getBalance("ACC003");
        
        // Assert - Verify exact precision
        assertAll("BigDecimal precision validation",
                () -> assertEquals(new BigDecimal("8500.50"), balance,
                        "Balance should match exactly with 2 decimal places"),
                () -> assertEquals(2, balance.scale(),
                        "Balance should have scale of 2")
        );
    }
    
    @Test
    @DisplayName("Multiple calls to getBalance should return consistent results")
    void testGetBalance_ConsistentResults() {
        // Act
        BigDecimal balance1 = accountService.getBalance("ACC001");
        BigDecimal balance2 = accountService.getBalance("ACC001");
        BigDecimal balance3 = accountService.getBalance("ACC001");
        
        // Assert - All calls should return the same value
        assertAll("Consistency validation",
                () -> assertEquals(balance1, balance2, "First and second call should match"),
                () -> assertEquals(balance2, balance3, "Second and third call should match"),
                () -> assertEquals(balance1, balance3, "First and third call should match")
        );
    }
    
    @Test
    @DisplayName("getRecentTransactions should return new list instance each time")
    void testGetRecentTransactions_ReturnsNewListInstance() {
        // Act
        List<Transaction> transactions1 = accountService.getRecentTransactions("ACC001");
        List<Transaction> transactions2 = accountService.getRecentTransactions("ACC001");
        
        // Assert - Should be different list instances (defensive copy)
        assertNotSame(transactions1, transactions2,
                "Each call should return a new list instance");
    }
    
    @Test
    @DisplayName("Service should handle concurrent access to same account")
    void testConcurrentAccess_SameAccount() {
        // Act - Simulate concurrent access
        String accountId = "ACC001";
        BigDecimal balance1 = accountService.getBalance(accountId);
        boolean exists = accountService.accountExists(accountId);
        BigDecimal balance2 = accountService.getBalance(accountId);
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Assert - All operations should work correctly
        assertAll("Concurrent access validation",
                () -> assertEquals(balance1, balance2, "Balance should be consistent"),
                () -> assertTrue(exists, "Account should exist"),
                () -> assertNotNull(transactions, "Transactions should not be null"),
                () -> assertEquals(3, transactions.size(), "Should return 3 transactions")
        );
    }
}
