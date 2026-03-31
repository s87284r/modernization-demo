package com.modernization.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for account balance query.
 * Corresponds to the .NET Core balance response format.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceResponse {
    
    /**
     * Account ID
     */
    private String accountId;
    
    /**
     * Account balance
     */
    private BigDecimal balance;
    
    /**
     * Currency code (fixed as "TWD")
     */
    private String currency;
}
