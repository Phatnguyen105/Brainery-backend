package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.response.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class BaseController {

    @Autowired
    private MessageService messageService;

    protected <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.of("SUCCESS", messageService.getMessage("api.success"), data));
    }

    protected <T> ResponseEntity<ApiResponse<T>> ok(String messageKey, T data) {
        return ResponseEntity.ok(ApiResponse.of("SUCCESS", messageService.getMessage(messageKey), data));
    }

    protected <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("CREATED", messageService.getMessage("api.created"), data));
    }
}
