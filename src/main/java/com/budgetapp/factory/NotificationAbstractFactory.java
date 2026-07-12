package com.budgetapp.factory;

//İlayda Meryem Coşkun - 241201019

import javax.swing.*;
import java.awt.*;

public interface NotificationAbstractFactory {
    NotificationDialog createDialog();
    StatusMessage createStatusMessage();
}

class WarningNotificationFactory implements NotificationAbstractFactory {
    @Override
    public NotificationDialog createDialog() { return new WarningDialog(); }
    @Override
    public StatusMessage createStatusMessage() { return new WarningStatus(); }
}

class WarningDialog implements NotificationDialog {
    @Override
    public void show(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }
}

class WarningStatus implements StatusMessage {
    @Override
    public String format(String message) { return "⚠️ " + message; }
    @Override
    public Color getColor() { return new Color(220, 80, 60); }
}


class SuccessNotificationFactory implements NotificationAbstractFactory {
    @Override
    public NotificationDialog createDialog() { return new SuccessDialog(); }
    @Override
    public StatusMessage createStatusMessage() { return new SuccessStatus(); }
}

class SuccessDialog implements NotificationDialog {
    @Override
    public void show(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Başarılı", JOptionPane.INFORMATION_MESSAGE);
    }
}

class SuccessStatus implements StatusMessage {
    @Override
    public String format(String message) { return "✅ " + message; }
    @Override
    public Color getColor() { return new Color(46, 160, 67); }
}