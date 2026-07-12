package com.budgetapp.model;

//İlayda Meryem Coşkun - 241201019

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private double amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;      

    @Enumerated(EnumType.STRING)
    private Category category;

    private LocalDate date;
    private String note;
    private boolean recurring;         
    private int reminderDaysBefore;    

    public Transaction() {}

    public Transaction(String title, double amount, TransactionType type,
                       Category category, LocalDate date, String note,
                       boolean recurring, int reminderDaysBefore) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.note = note;
        this.recurring = recurring;
        this.reminderDaysBefore = reminderDaysBefore;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }
    public int getReminderDaysBefore() { return reminderDaysBefore; }
    public void setReminderDaysBefore(int reminderDaysBefore) { this.reminderDaysBefore = reminderDaysBefore; }

    @Override
    public String toString() {
        return String.format("[%s] %s - %.2f TL (%s)", type, title, amount, category);
    }
}
