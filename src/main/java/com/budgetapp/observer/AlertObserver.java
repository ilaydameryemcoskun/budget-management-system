package com.budgetapp.observer;

//İlayda Meryem Coşkun - 241201019

import javax.swing.*;
import java.awt.*;

public class AlertObserver implements BudgetObserver {
    private Component parentComponent;

    public AlertObserver(Component parentComponent) {
        this.parentComponent = parentComponent;
    }

    @Override
    public void onBudgetLimitExceeded(String category, double spent, double limit) {
        SwingUtilities.invokeLater(() -> {
            String message = String.format(
                "⚠️  BÜTÇE LİMİT UYARISI\n\n" +
                "Kategori: %s\n" +
                "Harcanan Tutar: %.2f TL\n" +
                "Belirlenen Limit: %.2f TL\n\n" +
                "Bu kategoride planlanan harcama limitini aştınız!",
                category, spent, limit
            );
            JOptionPane.showMessageDialog(
                parentComponent,
                message,
                "Bütçe Sınırı Aşıldı",
                JOptionPane.WARNING_MESSAGE
            );
        });
    }
}