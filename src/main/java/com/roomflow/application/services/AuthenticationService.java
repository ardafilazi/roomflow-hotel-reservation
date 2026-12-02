package com.roomflow.application.services;

import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.exceptions.AuthorizationException;

/**
 * Handles login credential verification.
 * Accepts either userId or email as the login identifier.
 * SRP: only authentication — no role-checking, no business logic.
 *
 * LOGIN FLOW:
 * 1. Try to find user by userId (exact match)
 * 2. If not found, try to find by email
 * 3. Verify password
 *
 * This keeps the domain model (userId as primary key) intact
 * while providing email-based login as a UX convenience.
 */
public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticates by userId OR email + password.
     * Plain-text comparison per Phase 1 boundary (no hashing in scope).
     */
    public Guest authenticate(String userIdOrEmail, String password) {
        // Try userId first, then email
        Guest guest = userRepository.findById(userIdOrEmail)
            .or(() -> userRepository.findByEmail(userIdOrEmail))
            .orElseThrow(() -> new AuthorizationException(
                "No account found for: " + userIdOrEmail));

        if (!guest.getPassword().equals(password)) {
            throw new AuthorizationException("Incorrect password.");
        }
        return guest;
    }
}
