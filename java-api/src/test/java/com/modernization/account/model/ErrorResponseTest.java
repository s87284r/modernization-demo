package com.modernization.account.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ErrorResponse DTO using JUnit 5.
 */
@DisplayName("ErrorResponse DTO Unit Tests")
class ErrorResponseTest {
    
    @Test
    @DisplayName("ErrorResponse should be created with builder pattern")
    void testErrorResponseBuilder() {
        // Arrange
        String error = "帳戶不存在";
        String accountId = "ACC999";
        
        // Act
        ErrorResponse response = ErrorResponse.builder()
                .error(error)
                .accountId(accountId)
                .build();
        
        // Assert
        assertAll("ErrorResponse builder validation",
                () -> assertNotNull(response),
                () -> assertEquals(error, response.getError()),
                () -> assertEquals(accountId, response.getAccountId())
        );
    }
    
    @Test
    @DisplayName("ErrorResponse should support no-args constructor")
    void testNoArgsConstructor() {
        // Act
        ErrorResponse response = new ErrorResponse();
        
        // Assert
        assertNotNull(response);
    }
    
    @Test
    @DisplayName("ErrorResponse should support all-args constructor")
    void testAllArgsConstructor() {
        // Arrange
        String error = "帳戶不存在";
        String accountId = "ACC999";
        
        // Act
        ErrorResponse response = new ErrorResponse(error, accountId);
        
        // Assert
        assertAll("All-args constructor validation",
                () -> assertEquals(error, response.getError()),
                () -> assertEquals(accountId, response.getAccountId())
        );
    }
    
    @Test
    @DisplayName("ErrorResponse setters should work correctly")
    void testSetters() {
        // Arrange
        ErrorResponse response = new ErrorResponse();
        String error = "帳戶不存在";
        String accountId = "ACC999";
        
        // Act
        response.setError(error);
        response.setAccountId(accountId);
        
        // Assert
        assertAll("Setter validation",
                () -> assertEquals(error, response.getError()),
                () -> assertEquals(accountId, response.getAccountId())
        );
    }
    
    @Test
    @DisplayName("ErrorResponse should support equals and hashCode")
    void testEqualsAndHashCode() {
        // Arrange
        ErrorResponse response1 = ErrorResponse.builder()
                .error("帳戶不存在")
                .accountId("ACC999")
                .build();
        
        ErrorResponse response2 = ErrorResponse.builder()
                .error("帳戶不存在")
                .accountId("ACC999")
                .build();
        
        // Assert
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
