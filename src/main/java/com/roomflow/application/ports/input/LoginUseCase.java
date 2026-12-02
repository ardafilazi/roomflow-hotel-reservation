package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;

/** Input Port: user login — returns authenticated Guest or throws AuthenticationException. */
public interface LoginUseCase {
    Guest execute(String userId, String password);
}
