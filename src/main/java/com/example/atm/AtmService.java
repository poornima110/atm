package com.example.atm;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AtmService {
    private BigDecimal balance = new BigDecimal("1000.00");
    private final List<String> transactions = new ArrayList<>();
    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public synchronized BigDecimal getBalance() {
        return balance;
    }

    public synchronized List<String> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public synchronized String deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            return "Enter an amount greater than zero.";
        }

        balance = balance.add(amount);
        addTransaction("Deposit", amount);
        return null;
    }

    public synchronized String withdraw(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            return "Enter an amount greater than zero.";
        }

        if (amount.compareTo(balance) > 0) {
            return "Insufficient funds.";
        }

        balance = balance.subtract(amount);
        addTransaction("Withdrawal", amount);
        return null;
    }

    private void addTransaction(String type, BigDecimal amount) {
        transactions.add(0, String.format(
                "%s — %s — $%s",
                LocalDateTime.now().format(formatter),
                type,
                amount.setScale(2)
        ));
    }
}
