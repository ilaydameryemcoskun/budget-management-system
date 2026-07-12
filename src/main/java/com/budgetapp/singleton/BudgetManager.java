package com.budgetapp.singleton;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.observer.BudgetObserver;

import java.util.ArrayList;
import java.util.List;


public class BudgetManager {

    private static volatile BudgetManager instance;

    private double totalBalance;
    private double totalIncome;
    private double totalExpense;
    private final List<BudgetObserver> observers = new ArrayList<>();

    private BudgetManager() {
        this.totalBalance = 0.0;
        this.totalIncome = 0.0;
        this.totalExpense = 0.0;
    }

    public static BudgetManager getInstance() {
        if (instance == null) {
            synchronized (BudgetManager.class) {
                if (instance == null) {
                    instance = new BudgetManager();
                }
            }
        }
        return instance;
    }

    public void addIncome(double amount) {
        this.totalIncome += amount;
        this.totalBalance += amount;
    }

    public void addExpense(double amount) {
        this.totalExpense += amount;
        this.totalBalance -= amount;
    }

    public void removeTransaction(double amount, boolean isIncome) {
        if (isIncome) {
            this.totalIncome -= amount;
            this.totalBalance -= amount;
        } else {
            this.totalExpense -= amount;
            this.totalBalance += amount;
        }
    }

    public void recalculate(double income, double expense) {
        this.totalIncome = income;
        this.totalExpense = expense;
        this.totalBalance = income - expense;
    }

    public void addObserver(BudgetObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(String category, double spent, double limit) {
        for (BudgetObserver observer : observers) {
            observer.onBudgetLimitExceeded(category, spent, limit);
        }
    }

    public List<BudgetObserver> getObservers() { return observers; }
    public double getTotalBalance() { return totalBalance; }
    public double getTotalIncome() { return totalIncome; }
    public double getTotalExpense() { return totalExpense; }
}
