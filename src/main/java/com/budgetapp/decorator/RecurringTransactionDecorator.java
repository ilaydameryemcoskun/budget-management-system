package com.budgetapp.decorator;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Transaction;

public class RecurringTransactionDecorator extends TransactionDecorator {

    public RecurringTransactionDecorator(Transaction transaction) {
        super(transaction);
    }
    @Override
    public String getDecoratedTitle() {
        return "🔄 [TEKRARLAYAN] " + wrapped.getTitle();
    }
    @Override
    public double getEffectiveAmount() {
        return wrapped.getAmount();
    }
    @Override
    public String getDescription() {
        return String.format("Düzenli ödeme - %s (Her ay %d gün önce hatırla)",
            wrapped.getTitle(), wrapped.getReminderDaysBefore());
    }
}
