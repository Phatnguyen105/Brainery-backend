package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.AuthService;
import com.fudn.brainery.presentation.request.RegisterRequest;
import com.fudn.brainery.presentation.response.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class RegisterUseCase {

    private final AuthService authService;

    public RegisterUseCase(AuthService authService) {
        this.authService = authService;
    }

    public UserResponse execute(RegisterRequest request) {
        return authService.register(request);
    }
}
