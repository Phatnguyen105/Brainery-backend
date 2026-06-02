package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.usecase.LoginUseCase;
import com.fudn.brainery.application.usecase.LogoutUseCase;
import com.fudn.brainery.application.usecase.RefreshTokenUseCase;
import com.fudn.brainery.application.usecase.RegisterUseCase;
import com.fudn.brainery.presentation.request.LoginRequest;
import com.fudn.brainery.presentation.request.LogoutRequest;
import com.fudn.brainery.presentation.request.RefreshTokenRequest;
import com.fudn.brainery.presentation.request.RegisterRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.TokenResponse;
import com.fudn.brainery.presentation.response.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController extends BaseController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;

    public AuthController(
            RegisterUseCase registerUseCase,
            LoginUseCase loginUseCase,
            RefreshTokenUseCase refreshTokenUseCase,
            LogoutUseCase logoutUseCase
    ) {
        this.registerUseCase = registerUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = registerUseCase.execute(request);
        return ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = loginUseCase.execute(request);
        return ok(token);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse token = refreshTokenUseCase.execute(request);
        return ok(token);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        logoutUseCase.execute(request);
        return ok(null);
    }
}
