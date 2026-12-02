package com.roomflow.application.services;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.exceptions.AuthorizationException;
import com.roomflow.domain.valueobjects.Role;

/**
 * Enforces role-based access control.
 * SRP: only authorization — not authentication, not business logic.
 *
 * Use case implementations call requireRole() before performing
 * privileged operations, keeping access control out of Presentation.
 *
 * NFR-08: "All operations will be restricted based on the user's assigned role."
 */
public class AuthorizationService {

    /**
     * Throws AuthorizationException if the user does not hold the required role.
     * MANAGER is treated as having all RECEPTIONIST permissions.
     */
    public void requireRole(Guest user, Role requiredRole) {
        if (user == null) throw new AuthorizationException("No user is logged in.");

        boolean permitted = switch (requiredRole) {
            case GUEST        -> true; // everyone is at least a guest
            case RECEPTIONIST -> user.getRole() == Role.RECEPTIONIST
                                 || user.getRole() == Role.MANAGER;
            case MANAGER      -> user.getRole() == Role.MANAGER;
        };

        if (!permitted) {
            throw new AuthorizationException(
                String.format("Access denied. Required role: %s, your role: %s",
                    requiredRole, user.getRole()));
        }
    }
}
