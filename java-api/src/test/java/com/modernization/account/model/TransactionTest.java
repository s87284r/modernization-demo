package com.modernization.account.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Transaction model using JUnit 5.
 * Tests model creation, getters, setters, and builder pattern.
 */
@DisplayName("Transaction Model Unit Tests")
class TransactionTest {
    
    @Test
    @DisplayName("Transaction should be created with builder pattern")
    void testTransactionBuilder() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = new BigDecimal("-500");
        String description = "ATM 提款";
        BigDecimal balance = new BigDecimal("50000.00");
        
        // Act
        Transaction transaction = Transaction.builder()
                .date(now)
                .amount(amount)
                .description(description)
                .balance(balance)
                .build();
        
        // Assert
        assertAll("Transaction builder validation",
                () -> assertNotNull(transaction, "Transaction should not be null"),
                () -> assertEquals(now, transaction.getDate(), "Date should match"),
                () -> assertEquals(amount, transaction.getAmount(), "Amount should match"),
                () -> assertEquals(description, transaction.getDescription(), "Description should match"),
                () -> assertEquals(balance, transaction.getBalance(), "Balance should match")
        );
    }
    
    @Test
    @DisplayName("Transaction should support no-args constructor")
    void testNoArgsConstructor() {
        // Act
        Transaction transaction = new Transaction();
        
        // Assert
        assertNotNull(transaction, "Transaction should be created with no-args constructor");
    }
    
    @Test
    @DisplayName("Transaction should support all-args constructor")
    void testAllArgsConstructor() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = new BigDecimal("3000");
        String description = "薪資入帳";
        BigDecimal balance = new BigDecimal("50500.00");
        
        // Act
        Transaction transaction = new Transaction(now, amount, description, balance);
        
        // Assert
        assertAll("All-args constructor validation",
                () -> assertEquals(now, transaction.getDate()),
                () -> assertEquals(amount, transaction.getAmount()),
                () -> assertEquals(description, transaction.getDescription()),
                () -> assertEquals(balance, transaction.getBalance())
        );
    }
    
    @Test
    @DisplayName("Transaction setters should work correctly")
    void testSetters() {
        // Arrange
        Transaction transaction = new Transaction();
        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = new BigDecimal("-1200");
        String description = "信用卡繳費";
        BigDecimal balance = new BigDecimal("47500.00");
        
        // Act
        transaction.setDate(now);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setBalance(balance);
        
        // Assert
        assertAll("Setter validation",
                () -> assertEquals(now, transaction.getDate()),
                () -> assertEquals(amount, transaction.getAmount()),
                () -> assertEquals(description, transaction.getDescription()),
                () -> assertEquals(balance, transaction.getBalance())
        );
    }
    
    @Test
    @DisplayName("Transaction should support equals and hashCode")
    void testEqualsAndHashCode() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Transaction transaction1 = Transaction.builder()
                .date(now)
                .amount(new BigDecimal("-500"))
                .description("ATM 提款")
                .balance(new BigDecimal("50000.00"))
                .build();
        
        Transaction transaction2 = Transaction.builder()
                .date(now)
                .amount(new BigDecimal("-500"))
                .description("ATM 提款")
                .balance(new BigDecimal("50000.00"))
                .build();
        
        // Assert
        assertEquals(transaction1, transaction2, "Transactions with same values should be equal");
        assertEquals(transaction1.hashCode(), transaction2.hashCode(), "Hash codes should match");
    }
    
    @Test
    @DisplayName("Transaction toString should contain all fields")
    void testToString() {
        // Arrange
        Transaction transaction = Transaction.builder()
                .date(LocalDateTime.now())
                .amount(new BigDecimal("-500"))
                .description("ATM 提款")
                .balance(new BigDecimal("50000.00"))
                .build();
        
        // Act
        String toString = transaction.toString();
        
        // Assert
        assertAll("ToString validation",
                () -> assertNotNull(toString, "ToString should not be null"),
                () -> assertTrue(toString.contains("amount"), "Should contain 'amount'"),
                () -> assertTrue(toString.contains("description"), "Should contain 'description'"),
                () -> assertTrue(toString.contains("balance"), "Should contain 'balance'")
        );
    }
}
