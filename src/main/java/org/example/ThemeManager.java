package org.example;

import java.awt.Color;
import java.awt.Font;

public class ThemeManager {

    public enum Theme {
        DARK("Tmavá téma"),
        LIGHT("Svetlá téma");

        private final String displayName;

        Theme(String d) { this.displayName = d; }

        public String getDisplayName() { return displayName; }
    }
    private static Theme currentTheme = Theme.DARK;
    private static int baseFontSize = 16;
    public static void setTheme(Theme theme) { currentTheme = theme; }
    public static Theme getTheme() { return currentTheme; }
    public static int getBaseFontSize() { return baseFontSize; }
    public static void setBaseFontSize(int size) { baseFontSize = Math.max(10, Math.min(28, size)); }
    public static Font getRegularFont() { return new Font("Monospaced", Font.PLAIN, baseFontSize); }
    public static Font getBoldFont()    { return new Font("Courier New", Font.BOLD,  baseFontSize); }
    public static Font getFracFont()    { return new Font("Monospaced", Font.PLAIN, baseFontSize + 4); }
    public static Color getTitleColor()          { return getAccentColor(); }
    public static Color getMainBackground()      { return currentTheme == Theme.LIGHT ? new Color(250, 250, 250) : new Color(30, 30, 30); }
    public static Color getPanelBackground()     { return currentTheme == Theme.LIGHT ? new Color(240, 240, 240) : new Color(40, 40, 40); }
    public static Color getSecondaryBackground() { return currentTheme == Theme.LIGHT ? Color.WHITE : new Color(45, 45, 45); }
    public static Color getTextColor()           { return currentTheme == Theme.LIGHT ? Color.BLACK : Color.WHITE; }
    public static Color getAxisColor()           { return currentTheme == Theme.LIGHT ? Color.DARK_GRAY : Color.WHITE; }
    public static Color getAccentColor()         { return currentTheme == Theme.LIGHT ? new Color(0, 102, 204) : new Color(76, 175, 80); }
    public static Color getGridColor()           { return currentTheme == Theme.LIGHT ? new Color(210, 210, 210) : new Color(60, 60, 60); }
    public static Color getBorderColor()         { return currentTheme == Theme.LIGHT ? new Color(180, 180, 180) : Color.GRAY; }
    public static Color getGraphBackground()     { return currentTheme == Theme.LIGHT ? Color.WHITE : new Color(30, 30, 30); }
    public static Color getCurveColor()          { return currentTheme == Theme.LIGHT ? new Color(0, 80, 180) : new Color(0, 191, 255); }
    public static Color getPointColor()          { return currentTheme == Theme.LIGHT ? new Color(220, 50, 50) : new Color(255, 69, 0); }
}