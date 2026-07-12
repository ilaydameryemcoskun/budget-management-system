package com.budgetapp.factory;

//İlayda Meryem Coşkun - 241201019


import java.awt.Color;

public interface StatusMessage {
    String format(String message);
    Color getColor();
}