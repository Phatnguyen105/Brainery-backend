package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.NotificationService;
import com.fudn.brainery.presentation.request.NotificationRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.NotificationResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Notification APIs for current users and admin-created system notifications.
 */
@RestController
@RequestMapping("/api")
public class NotificationController extends BaseController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me/notifications")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> notifications(Principal principal, Pageable pageable) {
        return ok(PageResponse.from(notificationService.findMyNotifications(principal.getName(), pageable)));
    }

    @PatchMapping("/me/notifications/{notificationId}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(Principal principal, @PathVariable UUID notificationId) {
        return ok(notificationService.markNotificationRead(principal.getName(), notificationId));
    }

    @PatchMapping("/me/notifications/read-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> markAllRead(Principal principal) {
        notificationService.markAllNotificationsRead(principal.getName());
        return ok(null);
    }

    @DeleteMapping("/me/notifications/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID notificationId) {
        notificationService.deleteNotification(principal.getName(), notificationId);
        return ok(null);
    }

    @PostMapping("/admin/notifications")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<NotificationResponse>> create(@Valid @RequestBody NotificationRequest request) {
        return created(notificationService.createNotification(request));
    }
}
