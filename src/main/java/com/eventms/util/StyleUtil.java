package com.eventms.util;

/**
 * StyleUtil — centralized inline CSS constants for a consistent UI.
 */
public class StyleUtil {

    public static final String COLOR_PRIMARY   = "#2563EB";
    public static final String COLOR_SUCCESS   = "#16A34A";
    public static final String COLOR_DANGER    = "#DC2626";
    public static final String COLOR_WARNING   = "#D97706";
    public static final String COLOR_BG        = "#F1F5F9";
    public static final String COLOR_CARD      = "#FFFFFF";
    public static final String COLOR_TEXT      = "#1E293B";
    public static final String COLOR_MUTED     = "#64748B";
    public static final String COLOR_SIDEBAR   = "#1E40AF";

    public static final String BTN_PRIMARY =
        "-fx-background-color: " + COLOR_PRIMARY + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 8 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    public static final String BTN_SUCCESS =
        "-fx-background-color: " + COLOR_SUCCESS + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 8 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    public static final String BTN_DANGER =
        "-fx-background-color: " + COLOR_DANGER + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 8 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    public static final String BTN_SECONDARY =
        "-fx-background-color: #E2E8F0;" +
        "-fx-text-fill: " + COLOR_TEXT + ";" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 8 20;" +
        "-fx-background-radius: 6;" +
        "-fx-cursor: hand;";

    public static final String CARD =
        "-fx-background-color: " + COLOR_CARD + ";" +
        "-fx-background-radius: 10;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);" +
        "-fx-padding: 20;";

    public static final String INPUT =
        "-fx-background-color: #F8FAFC;" +
        "-fx-border-color: #CBD5E1;" +
        "-fx-border-radius: 6;" +
        "-fx-background-radius: 6;" +
        "-fx-padding: 8 12;" +
        "-fx-font-size: 14px;";

    public static final String LABEL_TITLE =
        "-fx-font-size: 22px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + COLOR_TEXT + ";";

    public static final String LABEL_SUBTITLE =
        "-fx-font-size: 14px;" +
        "-fx-text-fill: " + COLOR_MUTED + ";";

    public static final String SIDEBAR_BTN =
        "-fx-background-color: transparent;" +
        "-fx-text-fill: #BFD4FF;" +
        "-fx-font-size: 14px;" +
        "-fx-padding: 12 20;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-cursor: hand;" +
        "-fx-max-width: Infinity;";

    public static final String SIDEBAR_BTN_ACTIVE =
        "-fx-background-color: rgba(255,255,255,0.15);" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 20;" +
        "-fx-alignment: CENTER_LEFT;" +
        "-fx-cursor: hand;" +
        "-fx-background-radius: 8;" +
        "-fx-max-width: Infinity;";

    public static String statCard(String color) {
        return "-fx-background-color: " + color + ";" +
               "-fx-background-radius: 10;" +
               "-fx-padding: 20;" +
               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 8, 0, 0, 2);";
    }
}
