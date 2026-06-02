package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.AuthService;
import com.fudn.brainery.presentation.response.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserUseCase {

    private final AuthService authService;

    public CurrentUserUseCase(AuthService authService) {
        this.authService = authService;
    }

    public UserResponse execute(String email) {
        return authService.currentUser(email);
    }
}
