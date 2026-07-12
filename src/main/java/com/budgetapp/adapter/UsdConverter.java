package com.budgetapp.adapter;

//İlayda Meryem Coşkun - 241201019

public class UsdConverter implements CurrencyConverter {
    private static final double USD_TO_TRY = 38.50;

    @Override
    public double convertToTL(double amount) { return amount * USD_TO_TRY; }

    @Override
    public String getCurrencyName() { return "USD ($)"; }
}
