package com.budgetapp.factory;

//İlayda Meryem Coşkun - 241201019


public class NotificationFactoryProvider {
    public static NotificationAbstractFactory getFactory(String type) {
        return switch (type.toUpperCase()) {
            case "WARNING" -> new WarningNotificationFactory();
            case "SUCCESS" -> new SuccessNotificationFactory();
            default -> new SuccessNotificationFactory();
        };
    }
}