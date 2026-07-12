package com.budgetapp.strategy;

//İlayda Meryem Coşkun - 241201019

import com.budgetapp.model.Transaction;
import java.util.List;


public interface ReportStrategy {

  
    String generateReport(List<Transaction> transactions);

    String getReportName();
}
