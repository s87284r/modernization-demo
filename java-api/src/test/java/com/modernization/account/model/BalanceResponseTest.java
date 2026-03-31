package com.modernization.account.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BalanceResponse DTO using JUnit 5.
 */
@DisplayName("BalanceResponse DTO Unit Tests")
class BalanceResponseTest {
    
    @Test
    @DisplayName("BalanceResponse should be created with builder pattern")
    void testBalanceResponseBuilder() {
        // Arrange
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        String currency = "TWD";
        
        // Act
        BalanceResponse response = BalanceResponse.builder()
                .accountId(accountId)
                .balance(balance)
                .currency(currency)
                .build();
        
        // Assert
        assertAll("BalanceResponse builder validation",
                () -> assertNotNull(response),
                () -> assertEquals(accountId, response.getAccountId()),
                () -> assertEquals(balance, response.getBalance()),
                () -> assertEquals(currency, response.getCurrency())
        );
    }
    
    @Test
    @DisplayName("BalanceResponse should support no-args constructor")
    void testNoArgsConstructor() {
        // Act
        BalanceResponse response = new BalanceResponse();
        
        // Assert
        assertNotNull(response);
    }
    
    @Test
    @DisplayName("BalanceResponse should support all-args constructor")
    void testAllArgsConstructor() {
        // Arrange
        String accountId = "ACC002";
        BigDecimal balance = new BigDecimal("120000.00");
        String currency = "TWD";
        
        // Act
        BalanceResponse response = new BalanceResponse(accountId, balance, currency);
        
        // Assert
        assertAll("All-args constructor validation",
                () -> assertEquals(accountId, response.getAccountId()),
                () -> assertEquals(balance, response.getBalance()),
                () -> assertEquals(currency, response.getCurrency())
        );
    }
    
    @Test
    @DisplayName("BalanceResponse setters should work correctly")
    void testSetters() {
        // Arrange
        BalanceResponse response = new BalanceResponse();
        String accountId = "ACC003";
        BigDecimal balance = new BigDecimal("8500.50");
        String currency = "TWD";
        
        // Act
        response.setAccountId(accountId);
        response.setBalance(balance);
        response.setCurrency(currency);
        
        // Assert
        assertAll("Setter validation",
                () -> assertEquals(accountId, response.getAccountId()),
                () -> assertEquals(balance, response.getBalance()),
                () -> assertEquals(currency, response.getCurrency())
        );
    }
    
    @Test
    @DisplayName("BalanceResponse should support equals and hashCode")
    void testEqualsAndHashCode() {
        // Arrange
        BalanceResponse response1 = BalanceResponse.builder()
                .accountId("ACC001")
                .balance(new BigDecimal("50000.00"))
                .currency("TWD")
                .build();
        
        BalanceResponse response2 = BalanceResponse.builder()
                .accountId("ACC001")
                .balance(new BigDecimal("50000.00"))
                .currency("TWD")
                .build();
        
        // Assert
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
