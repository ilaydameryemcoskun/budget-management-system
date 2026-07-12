package com.budgetapp.model;

//İlayda Meryem Coşkun - 241201019

import jakarta.persistence.*;


@Entity
@Table(name = "budget_limits")
public class BudgetLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Category category;

    private double limitAmount;

    public BudgetLimit() {}

    public BudgetLimit(Category category, double limitAmount) {
        this.category = category;
        this.limitAmount = limitAmount;
    }

    public Long getId() { return id; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }
}
