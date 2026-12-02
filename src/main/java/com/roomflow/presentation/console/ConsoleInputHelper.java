package com.roomflow.presentation.console;

import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Presentation-layer helper for safe console input parsing.
 * All methods handle bad input gracefully — no crash, clear user message.
 *
 * Clean Architecture: this class lives in presentation only.
 * It never imports application or domain logic classes (except value objects
 * needed to construct domain-ready inputs).
 *
 * SRP: sole responsibility is input reading and basic format validation.
 *      Business rule validation stays in use cases.
 */
public class ConsoleInputHelper {

    private final Scanner scanner;

    public ConsoleInputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // ── Strings ───────────────────────────────────────────────────────────────

    /** Reads a non-empty trimmed string. Re-prompts if blank. */
    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("  ⚠ Input cannot be empty. Please try again.");
        }
    }

    /** Reads any string (may be empty). */
    public String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Reads a valid email: contains '@', no '|', no spaces, basic format check. */
    public String readEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("  ⚠ Email cannot be empty.");
            } else if (email.contains("|")) {
                System.out.println("  ⚠ Email cannot contain '|'.");
            } else if (email.contains(" ")) {
                System.out.println("  ⚠ Email cannot contain spaces.");
            } else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                System.out.println("  ⚠ Invalid email format (e.g. user@example.com).");
            } else {
                return email;
            }
        }
    }

    // ── Numbers ───────────────────────────────────────────────────────────────

    /**
     * Reads an integer within [min, max]. Re-prompts on bad input.
     * Use Integer.MIN_VALUE / Integer.MAX_VALUE for unbounded.
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.printf("  ⚠ Please enter a number between %d and %d.%n", min, max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Invalid number: \"" + line + "\". Please enter a whole number.");
            }
        }
    }

    /** Reads a positive integer (>= 1). */
    public int readPositiveInt(String prompt) {
        return readInt(prompt, 1, Integer.MAX_VALUE);
    }

    /** Reads a positive double as Money. Re-prompts on bad or non-positive input. */
    public Money readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value <= 0) {
                    System.out.println("  ⚠ Amount must be greater than 0.");
                } else {
                    return new Money(value);
                }
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Invalid amount: \"" + line + "\". Please enter a number (e.g. 1500 or 1500.00).");
            }
        }
    }

    // ── Dates ─────────────────────────────────────────────────────────────────

    /** Reads a date in yyyy-MM-dd format. Re-prompts on bad format. */
    public LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + " (yyyy-MM-dd): ");
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("  ⚠ Invalid date format: \"" + line + "\". Use yyyy-MM-dd (e.g. 2026-06-15).");
            }
        }
    }

    /**
     * Reads a check-in and check-out date, ensuring checkout > checkin.
     * Re-prompts the checkout date if it is not strictly after checkin.
     */
    public DateRange readDateRange() {
        LocalDate checkIn = readDate("Check-in date");
        while (true) {
            LocalDate checkOut = readDate("Check-out date");
            if (checkOut.isAfter(checkIn)) {
                try {
                    return new DateRange(checkIn, checkOut);
                } catch (IllegalArgumentException e) {
                    System.out.println("  ⚠ " + e.getMessage());
                }
            } else {
                System.out.println("  ⚠ Check-out date must be after check-in date (" + checkIn + ").");
            }
        }
    }

    /**
     * Reads a report date range (start < end).
     */
    public DateRange readReportDateRange() {
        System.out.println("  Enter report period:");
        LocalDate start = readDate("  Start date");
        while (true) {
            LocalDate end = readDate("  End date");
            if (end.isAfter(start)) {
                try {
                    return new DateRange(start, end);
                } catch (IllegalArgumentException e) {
                    System.out.println("  ⚠ " + e.getMessage());
                }
            } else {
                System.out.println("  ⚠ End date must be after start date (" + start + ").");
            }
        }
    }

    // ── Enums ─────────────────────────────────────────────────────────────────

    /**
     * Reads a valid enum constant. Case-insensitive. Re-prompts on invalid value.
     */
    public <T extends Enum<T>> T readEnum(String prompt, Class<T> enumType) {
        T[] constants = enumType.getEnumConstants();
        StringBuilder options = new StringBuilder();
        for (T c : constants) options.append(c.name()).append("/");
        if (options.length() > 0) options.setLength(options.length() - 1);

        while (true) {
            System.out.print(prompt + " (" + options + "): ");
            String line = scanner.nextLine().trim().toUpperCase();
            try {
                return Enum.valueOf(enumType, line);
            } catch (IllegalArgumentException e) {
                System.out.println("  ⚠ Invalid value: \"" + line + "\". Valid options: " + options);
            }
        }
    }

    // ── Services ──────────────────────────────────────────────────────────────

    /**
     * Reads optional services (comma-separated). Unknown names are warned and skipped.
     * Empty input returns empty list.
     */
    public List<ServiceType> readOptionalServices(String prompt) {
        System.out.print(prompt + " (BREAKFAST/SPA/PARKING, comma-separated, or ENTER to skip): ");
        String line = scanner.nextLine().trim();
        List<ServiceType> result = new ArrayList<>();
        if (line.isEmpty()) return result;
        for (String token : line.split(",")) {
            String name = token.trim().toUpperCase();
            try {
                result.add(ServiceType.valueOf(name));
            } catch (IllegalArgumentException e) {
                System.out.println("  ⚠ Unknown service skipped: \"" + token.trim() + "\"");
            }
        }
        return result;
    }

    // ── Menu selection ────────────────────────────────────────────────────────

    /**
     * Reads a menu selection string. Never throws. Returns empty string on blank.
     */
    public String readMenuChoice() {
        System.out.print("Choice: ");
        return scanner.nextLine().trim();
    }

    // ── Safe text for persistence ─────────────────────────────────────────────

    /**
     * Reads a non-empty string that does not contain the pipe character '|'.
     * Pipe is the delimiter used in users.txt — allowing it would corrupt the file.
     */
    public String readSafeText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("  ⚠ Input cannot be empty.");
            } else if (value.contains("|")) {
                System.out.println("  ⚠ Input cannot contain the '|' character.");
            } else {
                return value;
            }
        }
    }

    /**
     * Reads a person name: non-empty, no '|', no digits, letters/spaces/hyphens/apostrophes only.
     */
    public String readPersonName(String prompt) {
        while (true) {
            String value = readSafeText(prompt);
            if (value.matches(".*\\d.*")) {
                System.out.println("  ⚠ Name cannot contain numbers.");
            } else if (!value.matches("[\\p{L}\\s'\\-]+")) {
                System.out.println("  ⚠ Name can only contain letters, spaces, hyphens, or apostrophes.");
            } else {
                return value;
            }
        }
    }

    /**
     * Reads a password: non-empty, no '|'.
     */
    public String readSafePassword(String prompt) {
        while (true) {
            String value = readSafeText(prompt);
            if (value.length() < 1) {
                System.out.println("  ⚠ Password cannot be empty.");
            } else {
                return value;
            }
        }
    }

}
