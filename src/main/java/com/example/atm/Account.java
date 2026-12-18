package com.example.atm;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String pinHash;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance = new BigDecimal("1000.00");

    protected Account() {
        // Required by JPA
    }

    public Account(String username, String pinHash) {
        this.username = username;
        this.pinHash = pinHash;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPinHash() {
        return pinHash;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}