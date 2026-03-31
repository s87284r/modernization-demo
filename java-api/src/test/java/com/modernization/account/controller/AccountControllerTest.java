package com.modernization.account.controller;

import com.modernization.account.model.Transaction;
import com.modernization.account.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AccountController.
 * Tests REST API endpoints and HTTP responses.
 */
@WebMvcTest(AccountController.class)
class AccountControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private AccountService accountService;
    
    /**
     * Test GET /api/account/{accountId}/balance with existing account
     * Should return 200 OK with balance response
     */
    @Test
    void testGetBalance_Success() throws Exception {
        // Arrange
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(50000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    /**
     * Test GET /api/account/{accountId}/balance with non-existing account
     * Should return 404 Not Found with error response
     */
    @Test
    void testGetBalance_NotFound() throws Exception {
        // Arrange
        String accountId = "ACC999";
        
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }
    
    /**
     * Test GET /api/account/{accountId}/balance with account ACC002
     */
    @Test
    void testGetBalance_ACC002() throws Exception {
        // Arrange
        String accountId = "ACC002";
        BigDecimal balance = new BigDecimal("120000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(120000.00))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    /**
     * Test GET /api/account/{accountId}/balance with account ACC003
     */
    @Test
    void testGetBalance_ACC003() throws Exception {
        // Arrange
        String accountId = "ACC003";
        BigDecimal balance = new BigDecimal("8500.50");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(8500.50))
                .andExpect(jsonPath("$.currency").value("TWD"));
    }
    
    /**
     * Test GET /api/account/{accountId}/transactions with existing account
     * Should return 200 OK with transaction list
     */
    @Test
    void testGetTransactions_Success() throws Exception {
        // Arrange
        String accountId = "ACC001";
        List<Transaction> transactions = Arrays.asList(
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
                        .build(),
                Transaction.builder()
                        .date(LocalDateTime.now().minusDays(5))
                        .amount(new BigDecimal("-1200"))
                        .description("信用卡繳費")
                        .balance(new BigDecimal("47500.00"))
                        .build()
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].amount").value(-500))
                .andExpect(jsonPath("$[0].description").value("ATM 提款"))
                .andExpect(jsonPath("$[0].balance").value(50000.00))
                .andExpect(jsonPath("$[1].amount").value(3000))
                .andExpect(jsonPath("$[1].description").value("薪資入帳"))
                .andExpect(jsonPath("$[1].balance").value(50500.00))
                .andExpect(jsonPath("$[2].amount").value(-1200))
                .andExpect(jsonPath("$[2].description").value("信用卡繳費"))
                .andExpect(jsonPath("$[2].balance").value(47500.00));
    }
    
    /**
     * Test GET /api/account/{accountId}/transactions with non-existing account
     * Should return 404 Not Found with error response
     */
    @Test
    void testGetTransactions_NotFound() throws Exception {
        // Arrange
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("帳戶不存在"))
                .andExpect(jsonPath("$.accountId").value(accountId));
    }
    
    /**
     * Test GET /api/account/{accountId}/transactions returns correct content type
     */
    @Test
    void testGetTransactions_ContentType() throws Exception {
        // Arrange
        String accountId = "ACC001";
        List<Transaction> transactions = Arrays.asList(
                Transaction.builder()
                        .date(LocalDateTime.now().minusDays(1))
                        .amount(new BigDecimal("-500"))
                        .description("ATM 提款")
                        .balance(new BigDecimal("50000.00"))
                        .build()
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(transactions);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/transactions", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    /**
     * Test GET /api/account/{accountId}/balance returns correct content type
     */
    @Test
    void testGetBalance_ContentType() throws Exception {
        // Arrange
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // Act & Assert
        mockMvc.perform(get("/api/account/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
