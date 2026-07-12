package com.budgetapp.adapter;

//İlayda Meryem Coşkun - 241201019

public class EurConverter implements CurrencyConverter {
    private static final double EUR_TO_TRY = 41.80;

    @Override
    public double convertToTL(double amount) { return amount * EUR_TO_TRY; }

    @Override
    public String getCurrencyName() { return "EUR (€)"; }
}
