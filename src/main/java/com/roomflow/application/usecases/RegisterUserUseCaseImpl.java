package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.RegisterUserUseCase;
import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.Role;

public class RegisterUserUseCaseImpl implements RegisterUserUseCase {
    private final UserRepository userRepository;
    public RegisterUserUseCaseImpl(UserRepository userRepository) { this.userRepository = userRepository; }

    @Override
    public Guest execute(String name, String surname, String email, String password, Role role) {
        // Duplicate email check
        if (userRepository.findByEmail(email).isPresent()) {
            throw new com.roomflow.domain.exceptions.ReservationException(
                "An account with email '" + email + "' already exists.");
        }
        String prefix = role == Role.MANAGER ? "M" : role == Role.RECEPTIONIST ? "R" : "G";
        String id = userRepository.generateId(prefix);
        Guest guest = new Guest(id, name, surname, email, password, role);
        userRepository.save(guest);
        return guest;
    }
}
