package com.fudn.brainery.infrastructure.security;

import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class UnauthorizedEntryPoint implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;
    private final MessageService messageService;

    public UnauthorizedEntryPoint(JsonMapper jsonMapper, MessageService messageService) {
        this.jsonMapper = jsonMapper;
        this.messageService = messageService;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        ApiResponse<Void> apiResponse = ApiResponse.of(
                "UNAUTHORIZED",
                messageService.getMessage("unauthorized.authentication_required"),
                null
        );
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(jsonMapper.writeValueAsString(apiResponse));
    }
}
