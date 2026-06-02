package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.usecase.CurrentUserUseCase;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MeController extends BaseController {

    private final CurrentUserUseCase currentUserUseCase;

    public MeController(CurrentUserUseCase currentUserUseCase) {
        this.currentUserUseCase = currentUserUseCase;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(Authentication authentication) {
        String email = authentication.getName();
        UserResponse user = currentUserUseCase.execute(email);
        return ok(user);
    }
}
