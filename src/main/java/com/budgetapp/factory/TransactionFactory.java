package com.budgetapp.factory;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Category;
import com.budgetapp.model.Transaction;

import java.time.LocalDate;


public abstract class TransactionFactory {

   
    public abstract Transaction createTransaction(
        String title, double amount, Category category,
        LocalDate date, String note, boolean recurring, int reminderDays
    );

  
    public Transaction buildTransaction(
        String title, double amount, Category category,
        LocalDate date, String note, boolean recurring, int reminderDays
    ) {
        Transaction t = createTransaction(title, amount, category, date, note, recurring, reminderDays);
        System.out.println("Transaction created: " + t);
        return t;
    }
}
