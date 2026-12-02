package com.roomflow.presentation.gui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Shared GUI utility methods.
 * Centralises JOptionPane calls and common input validation for Swing panels.
 * Lives in presentation.gui — no imports from application or infrastructure.
 */
public final class GuiHelper {

    private GuiHelper() {}

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Parses a date string; shows a warning and returns null on bad format.
     */
    public static LocalDate parseDate(Component parent, String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            warn(parent, fieldName + " cannot be empty. Use format: yyyy-MM-dd");
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            warn(parent, "Invalid " + fieldName + ": \"" + text.trim()
                + "\". Use format: yyyy-MM-dd (e.g. 2026-06-15)");
            return null;
        }
    }

    /**
     * Parses a positive integer; shows a warning and returns -1 on error.
     */
    public static int parsePositiveInt(Component parent, String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            warn(parent, fieldName + " cannot be empty.");
            return -1;
        }
        try {
            int val = Integer.parseInt(text.trim());
            if (val <= 0) {
                warn(parent, fieldName + " must be greater than 0.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            warn(parent, fieldName + " must be a whole number. Got: \"" + text.trim() + "\"");
            return -1;
        }
    }

    /**
     * Parses a positive double; shows a warning and returns -1 on error.
     */
    public static double parsePositiveDouble(Component parent, String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            warn(parent, fieldName + " cannot be empty.");
            return -1;
        }
        try {
            double val = Double.parseDouble(text.trim());
            if (val <= 0) {
                warn(parent, fieldName + " must be greater than 0.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            warn(parent, fieldName + " must be a number. Got: \"" + text.trim() + "\"");
            return -1;
        }
    }

    /** Returns a consistent GridBagConstraints for form layouts. */
    public static GridBagConstraints formGbc(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = x; gbc.gridy = y;
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    // ── Name / text validation ────────────────────────────────────────────────

    /**
     * Validates a person name: non-empty, no '|', letters/spaces/hyphens/apostrophes only, no digits.
     * Returns error message string if invalid, null if valid.
     */
    public static String validatePersonName(String value, String fieldName) {
        if (value == null || value.trim().isEmpty())
            return fieldName + " cannot be empty.";
        if (value.contains("|"))
            return fieldName + " cannot contain the '|' character.";
        if (value.matches(".*\\d.*"))
            return fieldName + " cannot contain numbers.";
        if (!value.matches("[\\p{L}\\s'\\-]+"))
            return fieldName + " can only contain letters, spaces, hyphens, or apostrophes.";
        return null;
    }

    /**
     * Validates email: non-empty, no '|', no spaces, basic format check.
     * Returns error message string if invalid, null if valid.
     */
    public static String validateEmail(String value) {
        if (value == null || value.trim().isEmpty()) return "Email cannot be empty.";
        if (value.contains("|"))   return "Email cannot contain '|'.";
        if (value.contains(" "))   return "Email cannot contain spaces.";
        if (!value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            return "Invalid email format (e.g. user@example.com).";
        return null;
    }

    /**
     * Validates a safe text field (no pipe). Returns error message or null.
     */
    public static String validateSafeText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) return fieldName + " cannot be empty.";
        if (value.contains("|")) return fieldName + " cannot contain '|'.";
        return null;
    }

}
