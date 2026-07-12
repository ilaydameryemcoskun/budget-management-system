package com.budgetapp.adapter;

//İlayda Meryem Coşkun - 241201019

public class TlConverter implements CurrencyConverter {
    @Override
    public double convertToTL(double amount) { return amount; }

    @Override
    public String getCurrencyName() { return "TL (₺)"; }
}
