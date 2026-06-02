package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.AuthService;
import com.fudn.brainery.presentation.request.RefreshTokenRequest;
import com.fudn.brainery.presentation.response.TokenResponse;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenUseCase {

    private final AuthService authService;

    public RefreshTokenUseCase(AuthService authService) {
        this.authService = authService;
    }

    public TokenResponse execute(RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }
}
