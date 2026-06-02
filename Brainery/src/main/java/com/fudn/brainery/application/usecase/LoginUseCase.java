package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.AuthService;
import com.fudn.brainery.presentation.request.LoginRequest;
import com.fudn.brainery.presentation.response.TokenResponse;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {

    private final AuthService authService;

    public LoginUseCase(AuthService authService) {
        this.authService = authService;
    }

    public TokenResponse execute(LoginRequest request) {
        return authService.login(request);
    }
}
