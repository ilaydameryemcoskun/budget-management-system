package com.budgetapp;

// İlayda Meryem Coşkun - 241201019

import com.budgetapp.gui.BudgetGUI;
import com.budgetapp.service.BudgetServiceImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import javax.swing.*;


@SpringBootApplication
public class BudgetManagementApplication {

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");
        ApplicationContext ctx = SpringApplication.run(BudgetManagementApplication.class, args);

        BudgetServiceImpl service = ctx.getBean(BudgetServiceImpl.class);
        SwingUtilities.invokeLater(() -> {
            BudgetGUI gui = new BudgetGUI(service);
            gui.setVisible(true);
        });
    }
}
