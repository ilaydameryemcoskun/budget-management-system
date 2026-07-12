package com.budgetapp.strategy;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Category;
import com.budgetapp.model.Transaction;
import com.budgetapp.model.TransactionType;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

class MonthlyReportStrategy implements ReportStrategy {

    @Override
    public String generateReport(List<Transaction> transactions) {
        StringBuilder sb = new StringBuilder();
        sb.append("===== AYLIK RAPOR =====\n\n");

        Map<Month, List<Transaction>> byMonth = transactions.stream()
            .collect(Collectors.groupingBy(t -> t.getDate().getMonth()));

        byMonth.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                Month month = entry.getKey();
                List<Transaction> list = entry.getValue();
                double income = list.stream().filter(t -> t.getType() == TransactionType.INCOME)
                    .mapToDouble(Transaction::getAmount).sum();
                double expense = list.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                    .mapToDouble(Transaction::getAmount).sum();

                sb.append(month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("tr"))).append("\n");
                sb.append(String.format("  Gelir:   %.2f TL%n", income));
                sb.append(String.format("  Gider:   %.2f TL%n", expense));
                sb.append(String.format("  Net:     %.2f TL%n", income - expense));
                sb.append("\n");
            });

        return sb.toString();
    }

    @Override
    public String getReportName() { return "Aylık Özet"; }
}

class CategoryReportStrategy implements ReportStrategy {

    @Override
    public String generateReport(List<Transaction> transactions) {
        StringBuilder sb = new StringBuilder();
        sb.append("===== KATEGORİ RAPORU =====\n\n");

        Map<Category, Double> expenseByCategory = transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE)
            .collect(Collectors.groupingBy(
                Transaction::getCategory,
                Collectors.summingDouble(Transaction::getAmount)
            ));

        double total = expenseByCategory.values().stream().mapToDouble(Double::doubleValue).sum();

        expenseByCategory.entrySet().stream()
            .sorted(Map.Entry.<Category, Double>comparingByValue().reversed())
            .forEach(entry -> {
                double pct = total > 0 ? (entry.getValue() / total) * 100 : 0;
                sb.append(String.format("%-15s  %.2f TL  (%.1f%%)%n",
                    entry.getKey(), entry.getValue(), pct));
            });

        sb.append(String.format("%n%-15s  %.2f TL%n", "TOPLAM", total));
        return sb.toString();
    }

    @Override
    public String getReportName() { return "Kategori Dağılımı"; }
}

class IncomeExpenseReportStrategy implements ReportStrategy {

    @Override
    public String generateReport(List<Transaction> transactions) {
        StringBuilder sb = new StringBuilder();
        sb.append("===== GELİR / GİDER RAPORU =====\n\n");

        sb.append("-- GELİRLER --\n");
        transactions.stream()
            .filter(t -> t.getType() == TransactionType.INCOME)
            .forEach(t -> sb.append(String.format("  %-25s  +%.2f TL  [%s]%n",
                t.getTitle(), t.getAmount(), t.getDate())));

        sb.append("\n-- GİDERLER --\n");
        transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE)
            .forEach(t -> sb.append(String.format("  %-25s  -%.2f TL  [%s]%n",
                t.getTitle(), t.getAmount(), t.getDate())));

        double income = transactions.stream().filter(t -> t.getType() == TransactionType.INCOME)
            .mapToDouble(Transaction::getAmount).sum();
        double expense = transactions.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
            .mapToDouble(Transaction::getAmount).sum();

        sb.append(String.format("%nToplam Gelir:  %.2f TL%n", income));
        sb.append(String.format("Toplam Gider:  %.2f TL%n", expense));
        sb.append(String.format("Net Bakiye:    %.2f TL%n", income - expense));

        return sb.toString();
    }

    @Override
    public String getReportName() { return "Gelir/Gider Listesi"; }
}

public class ReportContext {

    private ReportStrategy strategy;

    public ReportContext(ReportStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(ReportStrategy strategy) {
        this.strategy = strategy;
    }

    public String executeReport(List<Transaction> transactions) {
        return strategy.generateReport(transactions);
    }

    public String getStrategyName() {
        return strategy.getReportName();
    }

    public static List<ReportStrategy> availableStrategies() {
        return List.of(
            new MonthlyReportStrategy(),
            new CategoryReportStrategy(),
            new IncomeExpenseReportStrategy()
        );
    }
}
