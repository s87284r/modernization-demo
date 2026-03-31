package com.modernization.account.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction model representing a bank account transaction.
 * Migrated from .NET Core Transaction class.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    
    /**
     * Transaction date and time
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private LocalDateTime date;
    
    /**
     * Transaction amount (positive for deposits, negative for withdrawals)
     */
    private BigDecimal amount;
    
    /**
     * Transaction description
     */
    private String description;
    
    /**
     * Account balance after this transaction
     */
    private BigDecimal balance;
}
