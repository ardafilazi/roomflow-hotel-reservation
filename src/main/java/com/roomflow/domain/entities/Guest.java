package com.roomflow.domain.entities;

import com.roomflow.domain.valueobjects.LoyaltyTier;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.Role;

/**
 * Domain entity representing a registered hotel guest.
 * Holds identity, credentials, and accumulated spending for loyalty calculation.
 *
 * NOTE: Password is stored as plain text per project boundary definition
 * (Phase 1, Section 1.3.2 — no hashing in scope).
 */
public class Guest {

    private final String id;
    private final String name;
    private final String surname;
    private final String email;
    private String password;
    private Money totalSpending;
    private final Role role;

    public Guest(String id, String name, String surname, String email,
                 String password, Role role) {
        this.id           = id;
        this.name         = name;
        this.surname      = surname;
        this.email        = email;
        this.password     = password;
        this.totalSpending = Money.ZERO;
        this.role         = role;
    }

    /** Used when loading a guest from file with a pre-existing spending amount. */
    public Guest(String id, String name, String surname, String email,
                 String password, Role role, Money totalSpending) {
        this(id, name, surname, email, password, role);
        this.totalSpending = totalSpending;
    }

    /** Adds the given amount to total spending and recomputes the loyalty tier. */
    public void addSpending(Money amount) {
        this.totalSpending = this.totalSpending.add(amount);
    }

    public LoyaltyTier getLoyaltyTier() {
        return LoyaltyTier.fromTotalSpending(totalSpending);
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getId()            { return id;           }
    public String getName()          { return name;         }
    public String getSurname()       { return surname;      }
    public String getFullName()      { return name + " " + surname; }
    public String getEmail()         { return email;        }
    public String getPassword()      { return password;     }
    public Money  getTotalSpending() { return totalSpending; }
    public Role   getRole()          { return role;         }

    @Override
    public String toString() {
        return String.format("[%s] %s %s (%s) | Tier: %s | Spent: %s",
            id, name, surname, role, getLoyaltyTier(), totalSpending);
    }
}
