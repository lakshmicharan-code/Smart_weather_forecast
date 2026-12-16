package com.smartweather.app;

import javax.swing.SwingUtilities;

import ui.MainWindow;

public class SmartWeatherApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}