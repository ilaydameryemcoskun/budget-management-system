package com.budgetapp.decorator;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Category;
import com.budgetapp.model.Transaction;
import com.budgetapp.model.TransactionType;
import java.time.LocalDate;


public abstract class TransactionDecorator {

    protected Transaction wrapped;

    public TransactionDecorator(Transaction transaction) {
        this.wrapped = transaction;
    }

    public abstract String getDecoratedTitle();
    public abstract double getEffectiveAmount();
    public abstract String getDescription();

    public Long getId() { return wrapped.getId(); }
    public TransactionType getType() { return wrapped.getType(); }
    public Category getCategory() { return wrapped.getCategory(); }
    public LocalDate getDate() { return wrapped.getDate(); }
    public String getNote() { return wrapped.getNote(); }
    public boolean isRecurring() { return wrapped.isRecurring(); }
    public Transaction getWrapped() { return wrapped; }
}
