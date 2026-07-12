package com.budgetapp.service;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.factory.ExpenseFactory;
import com.budgetapp.factory.IncomeFactory;
import com.budgetapp.factory.TransactionFactory;
import com.budgetapp.model.*;
import com.budgetapp.observer.LogObserver;
import com.budgetapp.singleton.BudgetManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
interface TransactionRepo extends JpaRepository<Transaction, Long> {
    List<Transaction> findByRecurringTrue();
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type = :type")
    Double sumByType(TransactionType type);
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.category = :category AND t.type = 'EXPENSE'")
    Double sumExpenseByCategory(Category category);
}

@Repository
interface LimitRepo extends JpaRepository<BudgetLimit, Long> {
    Optional<BudgetLimit> findByCategory(Category category);
}

@Repository
interface NoteRepo extends JpaRepository<UserNote, Long> {}

@Service
@Transactional
public class BudgetServiceImpl {

    private final TransactionRepo txRepo;
    private final LimitRepo       limitRepo;
    private final NoteRepo        noteRepo;

    private final TransactionFactory incomeFactory  = new IncomeFactory();
    private final TransactionFactory expenseFactory = new ExpenseFactory();

    private final BudgetManager budgetManager = BudgetManager.getInstance();

    public BudgetServiceImpl(TransactionRepo txRepo, LimitRepo limitRepo, NoteRepo noteRepo) {
        this.txRepo    = txRepo;
        this.limitRepo = limitRepo;
        this.noteRepo  = noteRepo;
        budgetManager.addObserver(new LogObserver());
    }


    public Transaction addIncome(String title, double amount, Category category,
                                  LocalDate date, String note, boolean recurring, int reminderDays) {
        Transaction t = incomeFactory.buildTransaction(title, amount, category, date, note, recurring, reminderDays);
        Transaction saved = txRepo.save(t);
        budgetManager.addIncome(amount);
        return saved;
    }

    public Transaction addExpense(String title, double amount, Category category,
                                   LocalDate date, String note, boolean recurring, int reminderDays) {
        Transaction t = expenseFactory.buildTransaction(title, amount, category, date, note, recurring, reminderDays);
        Transaction saved = txRepo.save(t);
        budgetManager.addExpense(amount);

        limitRepo.findByCategory(category).ifPresent(limit -> {
            Double spent = txRepo.sumExpenseByCategory(category);
            if (spent != null && spent > limit.getLimitAmount()) {
                budgetManager.notifyObservers(category.name(), spent, limit.getLimitAmount());
            }
        });
        return saved;
    }

    public void deleteTransaction(Long id) {
        txRepo.findById(id).ifPresent(t -> {
            txRepo.deleteById(id);
            budgetManager.removeTransaction(t.getAmount(), t.getType() == TransactionType.INCOME);
        });
    }

    public List<Transaction> getAllTransactions() { return txRepo.findAll(); }

    public List<Transaction> getUpcomingReminders() {
        LocalDate today = LocalDate.now();
        return txRepo.findByRecurringTrue().stream().filter(t -> {
            LocalDate nextDue = t.getDate();
            while (nextDue.isBefore(today)) nextDue = nextDue.plusMonths(1);
            long days = java.time.temporal.ChronoUnit.DAYS.between(today, nextDue);
            return days >= 0 && days <= t.getReminderDaysBefore();
        }).toList();
    }


    public BudgetLimit setBudgetLimit(Category category, double limit) {
        BudgetLimit bl = limitRepo.findByCategory(category)
            .orElse(new BudgetLimit(category, limit));
        bl.setLimitAmount(limit);
        return limitRepo.save(bl);
    }

    public List<BudgetLimit> getAllLimits() { return limitRepo.findAll(); }


    public UserNote addNote(String title, String content) {
        return noteRepo.save(new UserNote(title, content));
    }

    public List<UserNote> getAllNotes() { return noteRepo.findAll(); }

    public void deleteNote(Long id) { noteRepo.deleteById(id); }


    public void recalculateFromDb() {
        Double income  = txRepo.sumByType(TransactionType.INCOME);
        Double expense = txRepo.sumByType(TransactionType.EXPENSE);
        budgetManager.recalculate(income != null ? income : 0.0, expense != null ? expense : 0.0);
    }

    public BudgetManager getBudgetManager() { return budgetManager; }
}
