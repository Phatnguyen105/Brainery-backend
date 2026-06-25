package com.fudn.brainery.presentation.advice;

import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.domain.exception.BusinessException;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.FieldErrorResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageService messageService;

    public GlobalExceptionHandler(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Returns localized validation errors as the response payload.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<FieldErrorResponse>>> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldErrorResponse> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::mapFieldError)
                .collect(Collectors.toList());
        ApiResponse<List<FieldErrorResponse>> response = ApiResponse.of(
                "BAD_REQUEST",
                messageService.getMessage("api.validation_failed"),
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maps application exceptions into stable API codes and localized messages.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        HttpStatus status = mapStatus(ex.getCode());
        ApiResponse<Void> response = ApiResponse.of(ex.getCode(), ex.getMessage(), null);
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler({AuthorizationDeniedException.class, AccessDeniedException.class})
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(Exception ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.of("FORBIDDEN", messageService.getMessage("forbidden.access_denied"), null));
    }

    /**
     * Hides implementation details for unexpected failures.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnhandled(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.of("INTERNAL_SERVER_ERROR", messageService.getMessage("api.internal_error"), null));
    }

    private FieldErrorResponse mapFieldError(FieldError error) {
        String field = error.getField();
        String message = error.getDefaultMessage() == null
                ? messageService.getMessage("validation.invalid")
                : error.getDefaultMessage();
        return new FieldErrorResponse(field, message);
    }

    private HttpStatus mapStatus(String code) {
        return switch (code) {
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "DUPLICATE_RESOURCE" -> HttpStatus.CONFLICT;
            case "BAD_REQUEST" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
