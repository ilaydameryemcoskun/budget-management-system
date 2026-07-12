package com.budgetapp.observer;

//İlayda Meryem Coşkun - 241201019


public interface BudgetObserver {
    void onBudgetLimitExceeded(String category, double spent, double limit);
}
