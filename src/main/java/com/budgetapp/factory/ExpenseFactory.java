package com.budgetapp.factory;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Category;
import com.budgetapp.model.Transaction;
import com.budgetapp.model.TransactionType;

import java.time.LocalDate;


public class ExpenseFactory extends TransactionFactory {

    @Override
    public Transaction createTransaction(
        String title, double amount, Category category,
        LocalDate date, String note, boolean recurring, int reminderDays
    ) {
        return new Transaction(title, amount, TransactionType.EXPENSE,
            category, date, note, recurring, reminderDays);
    }
}