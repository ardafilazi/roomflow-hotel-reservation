package com.roomflow.infrastructure.persistence;

import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.Role;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Persists users to users.txt in the working directory.
 * Format: userId|password|role|name|surname|email|totalSpending
 *
 * FILE LOCATION: Printed at startup so the user knows where data is saved.
 */
public class FileUserRepository implements UserRepository {

    private static final String FILE_NAME = "users.txt";
    private static final String FILE_PATH;

    static {
        // Use absolute path relative to working directory for clarity
        FILE_PATH = Paths.get(System.getProperty("user.dir"), FILE_NAME).toString();
        System.out.println("[FileUserRepository] Data file: " + FILE_PATH);
    }

    private final Map<String, Guest> cache = new LinkedHashMap<>();

    public FileUserRepository() {
        loadFromFile();
    }

    @Override
    public void save(Guest guest) {
        cache.put(guest.getId(), guest);
        saveToFile();
    }

    @Override public Optional<Guest> findById(String id)       { return Optional.ofNullable(cache.get(id)); }
    @Override public List<Guest>    findAll()                  { return new ArrayList<>(cache.values()); }
    @Override public boolean        existsById(String id)      { return cache.containsKey(id); }
    @Override public Optional<Guest> findByEmail(String email) {
        return cache.values().stream().filter(g -> g.getEmail().equals(email)).findFirst();
    }

    @Override
    public String generateId(String prefix) {
        long count = cache.values().stream()
            .filter(g -> g.getId().startsWith(prefix)).count();
        return prefix + String.format("%03d", count + 1);
    }

    private void loadFromFile() {
        Path path = Paths.get(FILE_PATH);
        if (!Files.exists(path)) return;
        try {
            int lineNum = 0;
            for (String line : Files.readAllLines(path)) {
                lineNum++;
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length != 7) {
                        System.err.println("[FileUserRepository] Skipping malformed line "
                            + lineNum + " (expected 7 fields, got " + p.length + ")");
                        continue;
                    }
                    String id       = p[0].trim();
                    String password = p[1].trim();
                    Role   role     = Role.valueOf(p[2].trim());
                    String name     = p[3].trim();
                    String surname  = p[4].trim();
                    String email    = p[5].trim();
                    Money  spending = new Money(Double.parseDouble(p[6].trim()));
                    if (id.isEmpty()) continue;
                    cache.put(id, new Guest(id, name, surname, email, password, role, spending));
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("[FileUserRepository] Skipping malformed line "
                        + lineNum + ": " + e.getMessage());
                }
            }
            System.out.println("[FileUserRepository] Loaded " + cache.size() + " users.");
        } catch (IOException e) {
            System.err.println("[FileUserRepository] Could not load users: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH, false))) {
            for (Guest g : cache.values()) {
                pw.printf("%s|%s|%s|%s|%s|%s|%s%n",
                    g.getId(), g.getPassword(), g.getRole(),
                    g.getName(), g.getSurname(), g.getEmail(),
                    g.getTotalSpending().getAmount().toPlainString());
            }
        } catch (IOException e) {
            System.err.println("[FileUserRepository] Could not save users: " + e.getMessage());
        }
    }
}
