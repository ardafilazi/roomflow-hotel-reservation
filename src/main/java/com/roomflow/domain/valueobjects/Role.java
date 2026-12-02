package com.roomflow.domain.valueobjects;

/**
 * System roles enforced by AuthorizationService.
 * Manager inherits all Receptionist capabilities (enforced at the service level,
 * not through Java inheritance — keeping the enum flat and simple).
 */
public enum Role {
    GUEST,
    RECEPTIONIST,
    MANAGER
}
