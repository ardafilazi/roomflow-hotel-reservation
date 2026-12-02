package com.roomflow.application.ports.output;

import com.roomflow.domain.entities.Guest;
import java.util.List;
import java.util.Optional;

/**
 * Output Port: user persistence.
 * FileUserRepository implements this — persisting to users.txt.
 * Format: userId|password|role|name|surname|email|totalSpending
 */
public interface UserRepository {
    void           save(Guest guest);
    Optional<Guest> findById(String id);
    Optional<Guest> findByEmail(String email);
    List<Guest>    findAll();
    boolean        existsById(String id);
    /** Generates a unique ID for a new user of the given role prefix. */
    String         generateId(String rolePrefix);
}
