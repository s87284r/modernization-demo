package com.modernization.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application class.
 * Entry point for the Account API application.
 * 
 * Migrated from .NET Core Program.cs
 */
@SpringBootApplication
public class AccountApiApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AccountApiApplication.class, args);
    }
}
