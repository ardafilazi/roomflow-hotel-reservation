package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.LoginUseCase;
import com.roomflow.application.services.AuthenticationService;
import com.roomflow.domain.entities.Guest;

public class LoginUseCaseImpl implements LoginUseCase {
    private final AuthenticationService authService;
    public LoginUseCaseImpl(AuthenticationService authService) { this.authService = authService; }
    @Override public Guest execute(String userId, String password) { return authService.authenticate(userId, password); }
}
