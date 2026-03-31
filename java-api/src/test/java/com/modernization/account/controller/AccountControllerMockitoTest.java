package com.modernization.account.controller;

import com.modernization.account.model.BalanceResponse;
import com.modernization.account.model.ErrorResponse;
import com.modernization.account.model.Transaction;
import com.modernization.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccountController using Mockito.
 * Demonstrates advanced Mockito features including:
 * - @Mock and @InjectMocks annotations
 * - verify() for method call verification
 * - ArgumentCaptor for capturing method arguments
 * - times() for verifying call counts
 * - never() for verifying methods were not called
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountController Mockito Unit Tests")
class AccountControllerMockitoTest {
    
    @Mock
    private AccountService accountService;
    
    @InjectMocks
    private AccountController accountController;
    
    private String testAccountId;
    private BigDecimal testBalance;
    
    @BeforeEach
    void setUp() {
        testAccountId = "ACC001";
        testBalance = new BigDecimal("50000.00");
    }
    
    // ==================== getBalance() Tests ====================
    
    @Test
    @DisplayName("getBalance should return BalanceResponse when account exists")
    void testGetBalance_AccountExists_ReturnsBalanceResponse() {
        // Arrange
        when(accountService.getBalance(testAccountId)).thenReturn(testBalance);
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        
        // Act
        ResponseEntity<?> response = accountController.getBalance(testAccountId);
        
        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(testAccountId, balanceResponse.getAccountId());
        assertEquals(testBalance, balanceResponse.getBalance());
        assertEquals("TWD", balanceResponse.getCurrency());
        
        // Verify service methods were called exactly once
        verify(accountService, times(1)).getBalance(testAccountId);
        verify(accountService, times(1)).accountExists(testAccountId);
    }
    
    @Test
    @DisplayName("getBalance should return ErrorResponse when account does not exist")
    void testGetBalance_AccountNotExists_ReturnsErrorResponse() {
        // Arrange
        String nonExistentAccountId = "ACC999";
        when(accountService.accountExists(nonExistentAccountId)).thenReturn(false);
        
        // Act
        ResponseEntity<?> response = accountController.getBalance(nonExistentAccountId);
        
        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(nonExistentAccountId, errorResponse.getAccountId());
        
        // Verify only accountExists was called (getBalance is not called for non-existent accounts)
        verify(accountService).accountExists(nonExistentAccountId);
        verify(accountService, never()).getBalance(nonExistentAccountId);
    }
    
    @Test
    @DisplayName("getBalance should handle account with zero balance correctly")
    void testGetBalance_ZeroBalanceExistingAccount_ReturnsBalanceResponse() {
        // Arrange
        String zeroBalanceAccountId = "ACC004";
        when(accountService.getBalance(zeroBalanceAccountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(zeroBalanceAccountId)).thenReturn(true);
        
        // Act
        ResponseEntity<?> response = accountController.getBalance(zeroBalanceAccountId);
        
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(BigDecimal.ZERO, balanceResponse.getBalance());
        
        // Verify accountExists was called to distinguish from non-existent account
        verify(accountService).accountExists(zeroBalanceAccountId);
    }
    
    @Test
    @DisplayName("getBalance should use ArgumentCaptor to capture account ID")
    void testGetBalance_UsesArgumentCaptor() {
        // Arrange
        ArgumentCaptor<String> accountIdCaptor = ArgumentCaptor.forClass(String.class);
        when(accountService.accountExists(anyString())).thenReturn(true);
        when(accountService.getBalance(anyString())).thenReturn(testBalance);
        
        // Act
        accountController.getBalance(testAccountId);
        
        // Assert - Capture and verify the argument passed to accountExists
        verify(accountService).accountExists(accountIdCaptor.capture());
        assertEquals(testAccountId, accountIdCaptor.getValue());
    }
    
    @Test
    @DisplayName("getBalance should call service methods in correct order")
    void testGetBalance_CallsServiceMethodsInOrder() {
        // Arrange
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        when(accountService.getBalance(testAccountId)).thenReturn(testBalance);
        
        // Act
        accountController.getBalance(testAccountId);
        
        // Assert - Verify order of method calls (accountExists is called first)
        var inOrder = inOrder(accountService);
        inOrder.verify(accountService).accountExists(testAccountId);
        inOrder.verify(accountService).getBalance(testAccountId);
    }
    
    // ==================== getTransactions() Tests ====================
    
    @Test
    @DisplayName("getTransactions should return transaction list when account exists")
    void testGetTransactions_AccountExists_ReturnsTransactionList() {
        // Arrange
        List<Transaction> mockTransactions = Arrays.asList(
                Transaction.builder()
                        .date(LocalDateTime.now().minusDays(1))
                        .amount(new BigDecimal("-500"))
                        .description("ATM 提款")
                        .balance(new BigDecimal("50000.00"))
                        .build(),
                Transaction.builder()
                        .date(LocalDateTime.now().minusDays(2))
                        .amount(new BigDecimal("3000"))
                        .description("薪資入帳")
                        .balance(new BigDecimal("50500.00"))
                        .build()
        );
        
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        when(accountService.getRecentTransactions(testAccountId)).thenReturn(mockTransactions);
        
        // Act
        ResponseEntity<?> response = accountController.getTransactions(testAccountId);
        
        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof List);
        
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertEquals(2, transactions.size());
        assertEquals("ATM 提款", transactions.get(0).getDescription());
        assertEquals("薪資入帳", transactions.get(1).getDescription());
        
        // Verify service methods were called
        verify(accountService, times(1)).accountExists(testAccountId);
        verify(accountService, times(1)).getRecentTransactions(testAccountId);
    }
    
    @Test
    @DisplayName("getTransactions should return ErrorResponse when account does not exist")
    void testGetTransactions_AccountNotExists_ReturnsErrorResponse() {
        // Arrange
        String nonExistentAccountId = "ACC999";
        when(accountService.accountExists(nonExistentAccountId)).thenReturn(false);
        
        // Act
        ResponseEntity<?> response = accountController.getTransactions(nonExistentAccountId);
        
        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(nonExistentAccountId, errorResponse.getAccountId());
        
        // Verify accountExists was called but getRecentTransactions was NOT called
        verify(accountService).accountExists(nonExistentAccountId);
        verify(accountService, never()).getRecentTransactions(nonExistentAccountId);
    }
    
    @Test
    @DisplayName("getTransactions should handle empty transaction list")
    void testGetTransactions_EmptyList_ReturnsEmptyList() {
        // Arrange
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        when(accountService.getRecentTransactions(testAccountId)).thenReturn(Arrays.asList());
        
        // Act
        ResponseEntity<?> response = accountController.getTransactions(testAccountId);
        
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertNotNull(transactions);
        assertTrue(transactions.isEmpty());
    }
    
    @Test
    @DisplayName("getTransactions should not call getRecentTransactions if account does not exist")
    void testGetTransactions_AccountNotExists_DoesNotCallGetRecentTransactions() {
        // Arrange
        String nonExistentAccountId = "ACC999";
        when(accountService.accountExists(nonExistentAccountId)).thenReturn(false);
        
        // Act
        accountController.getTransactions(nonExistentAccountId);
        
        // Assert - Verify getRecentTransactions was never called
        verify(accountService, never()).getRecentTransactions(anyString());
    }
    
    @Test
    @DisplayName("getTransactions should verify exact number of service calls")
    void testGetTransactions_VerifyExactNumberOfCalls() {
        // Arrange
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        when(accountService.getRecentTransactions(testAccountId)).thenReturn(Arrays.asList());
        
        // Act
        accountController.getTransactions(testAccountId);
        accountController.getTransactions(testAccountId);
        
        // Assert - Verify methods were called exactly twice
        verify(accountService, times(2)).accountExists(testAccountId);
        verify(accountService, times(2)).getRecentTransactions(testAccountId);
    }
    
    // ==================== Edge Cases and Error Handling ====================
    
    @Test
    @DisplayName("getBalance should handle multiple accounts correctly")
    void testGetBalance_MultipleAccounts_HandlesCorrectly() {
        // Arrange
        String account1 = "ACC001";
        String account2 = "ACC002";
        BigDecimal balance1 = new BigDecimal("50000.00");
        BigDecimal balance2 = new BigDecimal("120000.00");
        
        when(accountService.accountExists(account1)).thenReturn(true);
        when(accountService.accountExists(account2)).thenReturn(true);
        when(accountService.getBalance(account1)).thenReturn(balance1);
        when(accountService.getBalance(account2)).thenReturn(balance2);
        
        // Act
        ResponseEntity<?> response1 = accountController.getBalance(account1);
        ResponseEntity<?> response2 = accountController.getBalance(account2);
        
        // Assert
        BalanceResponse balanceResponse1 = (BalanceResponse) response1.getBody();
        BalanceResponse balanceResponse2 = (BalanceResponse) response2.getBody();
        
        assertEquals(balance1, balanceResponse1.getBalance());
        assertEquals(balance2, balanceResponse2.getBalance());
        
        // Verify each account was checked and queried once
        verify(accountService, times(1)).accountExists(account1);
        verify(accountService, times(1)).accountExists(account2);
        verify(accountService, times(1)).getBalance(account1);
        verify(accountService, times(1)).getBalance(account2);
    }
    
    @Test
    @DisplayName("Controller should not have any interactions before method calls")
    void testNoInteractions_BeforeMethodCalls() {
        // Assert - Verify no interactions with mock before any method calls
        verifyNoInteractions(accountService);
    }
    
    @Test
    @DisplayName("getBalance should reset mock between tests")
    void testGetBalance_MockReset_WorksCorrectly() {
        // This test verifies that @BeforeEach properly resets mocks
        // Arrange
        when(accountService.accountExists(testAccountId)).thenReturn(true);
        when(accountService.getBalance(testAccountId)).thenReturn(testBalance);
        
        // Act
        accountController.getBalance(testAccountId);
        
        // Assert - Should only have been called once in this test
        verify(accountService, times(1)).accountExists(testAccountId);
        verify(accountService, times(1)).getBalance(testAccountId);
    }
}
