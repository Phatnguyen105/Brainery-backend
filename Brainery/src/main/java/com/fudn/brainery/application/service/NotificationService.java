package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.NotificationRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class NotificationService {
    private final NotificationRepository repository;
    public NotificationService(NotificationRepository repository) { this.repository = repository; }
    public Page<NotificationResponse> findMyNotifications(String userEmail, Pageable pageable) { return repository.findMyNotifications(userEmail, pageable); }
    @Transactional public NotificationResponse markNotificationRead(String userEmail, UUID notificationId) { return repository.markNotificationRead(userEmail, notificationId); }
    @Transactional public void markAllNotificationsRead(String userEmail) { repository.markAllNotificationsRead(userEmail); }
    @Transactional public void deleteNotification(String userEmail, UUID notificationId) { repository.deleteNotification(userEmail, notificationId); }
    @Transactional public NotificationResponse createNotification(NotificationRequest request) { return repository.createNotification(request); }
}
