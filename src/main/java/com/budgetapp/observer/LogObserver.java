package com.budgetapp.observer;

//İlayda Meryem Coşkun - 241201019

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogObserver implements BudgetObserver {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void onBudgetLimitExceeded(String category, double spent, double limit) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.printf("[%s] BUDGET EXCEEDED - Category: %s | Spent: %.2f TL | Limit: %.2f TL%n",
            timestamp, category, spent, limit);
    }
}
