package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.AuthService;
import com.fudn.brainery.presentation.request.LogoutRequest;
import org.springframework.stereotype.Service;

@Service
public class LogoutUseCase {

    private final AuthService authService;

    public LogoutUseCase(AuthService authService) {
        this.authService = authService;
    }

    public void execute(LogoutRequest request) {
        authService.logout(request);
    }
}
