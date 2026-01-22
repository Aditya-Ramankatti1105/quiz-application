package com.quizapp.ui;

/**
 * Color theme constants for consistent UI styling across the application
 */
public class ColorTheme {
    // Gradient backgrounds
    public static final String GRADIENT_PURPLE = "linear-gradient(to bottom right, #667eea 0%, #764ba2 100%)";
    public static final String GRADIENT_BLUE = "linear-gradient(to bottom right, #4facfe 0%, #00f2fe 100%)";
    public static final String GRADIENT_GREEN = "linear-gradient(to bottom right, #43e97b 0%, #38f9d7 100%)";
    public static final String GRADIENT_ORANGE = "linear-gradient(to bottom right, #fa709a 0%, #fee140 100%)";
    public static final String GRADIENT_SUNSET = "linear-gradient(to bottom right, #ff6b6b 0%, #feca57 100%)";
    
    // Primary colors
    public static final String PRIMARY_BLUE = "#3498db";
    public static final String PRIMARY_GREEN = "#27ae60";
    public static final String PRIMARY_RED = "#e74c3c";
    public static final String PRIMARY_PURPLE = "#9b59b6";
    public static final String PRIMARY_ORANGE = "#e67e22";
    public static final String PRIMARY_CYAN = "#1abc9c";
    
    // Vibrant colors
    public static final String VIBRANT_BLUE = "#4facfe";
    public static final String VIBRANT_GREEN = "#43e97b";
    public static final String VIBRANT_PURPLE = "#667eea";
    public static final String VIBRANT_PINK = "#fa709a";
    public static final String VIBRANT_ORANGE = "#ff9f43";
    public static final String VIBRANT_RED = "#ee5a6f";
    
    // Background colors
    public static final String BG_LIGHT = "#ecf0f1";
    public static final String BG_WHITE = "#ffffff";
    public static final String BG_DARK = "#2c3e50";
    
    // Text colors
    public static final String TEXT_DARK = "#2c3e50";
    public static final String TEXT_LIGHT = "#7f8c8d";
    public static final String TEXT_WHITE = "#ffffff";
    
    // Success/Warning/Error colors
    public static final String SUCCESS = "#27ae60";
    public static final String WARNING = "#f39c12";
    public static final String ERROR = "#e74c3c";
    public static final String INFO = "#3498db";
    
    // Shadow effects
    public static final String SHADOW_LIGHT = "dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2)";
    public static final String SHADOW_MEDIUM = "dropshadow(gaussian, rgba(0,0,0,0.3), 12, 0, 0, 4)";
    public static final String SHADOW_HEAVY = "dropshadow(gaussian, rgba(0,0,0,0.5), 18, 0, 0, 6)";
    
    // Button styles
    public static String getButtonStyle(String color) {
        return String.format(
            "-fx-background-color: %s; -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
            "-fx-cursor: hand; -fx-effect: %s;", 
            color, SHADOW_MEDIUM
        );
    }
    
    public static String getCardStyle() {
        return "-fx-background-color: white; -fx-background-radius: 15; " +
               "-fx-border-radius: 15; -fx-effect: " + SHADOW_LIGHT + ";";
    }
    
    public static String getGradientHeaderStyle(String gradient) {
        return "-fx-background: " + gradient + "; " +
               "-fx-background-radius: 12; -fx-padding: 20;";
    }
}
