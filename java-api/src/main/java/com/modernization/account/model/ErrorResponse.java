package com.modernization.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for error responses.
 * Corresponds to the .NET Core error response format.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    
    /**
     * Error message
     */
    private String error;
    
    /**
     * Account ID that caused the error
     */
    private String accountId;
}
