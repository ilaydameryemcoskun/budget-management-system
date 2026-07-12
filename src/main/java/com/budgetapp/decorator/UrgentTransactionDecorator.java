package com.budgetapp.decorator;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Transaction;

public class UrgentTransactionDecorator extends TransactionDecorator {

    public UrgentTransactionDecorator(Transaction transaction) {
        super(transaction);
    }
    @Override
    public String getDecoratedTitle() {
        return "🔴 [ACİL] " + wrapped.getTitle();
    }
    @Override
    public double getEffectiveAmount() {
        return wrapped.getAmount();
    }
    @Override
    public String getDescription() {
        return "Acil ödeme - " + wrapped.getTitle();
    }
}
