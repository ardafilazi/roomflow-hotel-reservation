package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.Role;

/** Input Port: user registration. */
public interface RegisterUserUseCase {
    Guest execute(String name, String surname, String email, String password, Role role);
}
